package com.sportpulse.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.apifootball.ApiFootballFixturesResponse;
import com.sportpulse.dto.apisports.ApiSportsGamesResponse;
import com.sportpulse.dto.fixtures.FixturesResponse;
import com.sportpulse.model.CachedFixtures;
import com.sportpulse.repository.CachedFixturesRepository;

@Service
public class FixturesService {

	private static final Logger log = LoggerFactory.getLogger(FixturesService.class);
	private static final Map<String, Set<String>> LIVE = Map.of(
			"football", Set.of("1H", "HT", "2H", "ET", "BT", "P", "LIVE"),
			"basketball", Set.of("Q1", "Q2", "Q3", "Q4", "OT", "BT", "HT"),
			"hockey", Set.of("P1", "P2", "P3", "OT", "PT", "BT"));
	private final Object[] refreshLocks = java.util.stream.IntStream.range(0, 64)
			.mapToObj(index -> new Object()).toArray();
	private final ApiSportsClient client;
	private final CachedFixturesRepository cacheRepository;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public FixturesService(ApiSportsClient client, CachedFixturesRepository cacheRepository) {
		this.client = client;
		this.cacheRepository = cacheRepository;
	}

	public FixturesResponse getFixtures(String sport, LocalDate date, ZoneId timezone) {
		return getFixtures(sport, date, timezone, false);
	}

	public FixturesResponse getFixtures(String sport, LocalDate date, ZoneId timezone, boolean automatic) {
		String cacheKey = "fixtures:" + sport + ":" + date + ":" + timezone.getId();
		synchronized (refreshLocks[Math.floorMod(cacheKey.hashCode(), refreshLocks.length)]) {
			return loadFixtures(cacheKey, sport, date, timezone, automatic);
		}
	}

	private FixturesResponse loadFixtures(String cacheKey, String sport, LocalDate date, ZoneId timezone, boolean automatic) {
		CachedFixtures cached = null;
		try {
			cached = cacheRepository.findById(cacheKey).orElse(null);
		} catch (Exception e) {
			log.warn("Fixture cache could not be read");
		}
		// Cap the lifetime of older cache entries created before live refresh was introduced.
		if (cached != null && cached.expiresAt().isAfter(Instant.now())
				&& expiresAt(cached.data(), sport).isAfter(Instant.now())) {
			return cached.data();
		}

		FixturesResponse response;
		try {
			response = fetchFixtures(sport, date, timezone, automatic);
		} catch (Exception e) {
			log.warn("Fixture provider request failed ({})", e.getClass().getSimpleName());
			if (cached != null) {
				return new FixturesResponse(cached.data().competitions(), cached.data().updatedAt(), true);
			}
			if (e instanceof ResponseStatusException providerError) {
				throw providerError;
			}
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Programul meciurilor nu este disponibil momentan. Încercați din nou mai târziu.");
		}
		try {
			cacheRepository.save(new CachedFixtures(cacheKey, response, expiresAt(response, sport)));
		} catch (Exception e) {
			log.warn("Fixture cache could not be saved");
		}
		return response;
	}

	private Instant expiresAt(FixturesResponse data, String sport) {
		Instant updated = data.updatedAt();
		Instant expiry = updated.plus(1, ChronoUnit.HOURS);
		for (var competition : data.competitions()) {
			for (var match : competition.matches()) {
				if (match.status() != null && LIVE.getOrDefault(sport, Set.of()).contains(match.status())) {
					return updated.plusSeconds(45);
				}
				Instant kickoff = match.kickoff();
				if (!"NS".equals(match.status()) || kickoff == null) continue;
				if (!kickoff.isAfter(updated) && kickoff.isAfter(updated.minus(4, ChronoUnit.HOURS))) {
					return updated.plusSeconds(45);
				}
				if (kickoff.isAfter(updated) && kickoff.isBefore(expiry)) expiry = kickoff;
			}
		}
		return expiry;
	}

	private FixturesResponse fetchFixtures(String sport, LocalDate date, ZoneId timezone, boolean automatic) throws Exception {
		Map<String, Object> parameters = new LinkedHashMap<>();
		parameters.put("date", date);
		parameters.put("timezone", timezone.getId());
		String path = sport.equals("football") ? "/fixtures" : "/games";
		var root = automatic ? client.getAutomatically(sport, path, parameters) : client.get(sport, path, parameters);
		if (!sport.equals("football")) {
			return mapGames(objectMapper.treeToValue(root, ApiSportsGamesResponse.class), sport);
		}
		var body = objectMapper.treeToValue(root, ApiFootballFixturesResponse.class);
		return mapFootball(body);
	}

	private FixturesResponse mapFootball(ApiFootballFixturesResponse body) {
		Map<Integer, List<ApiFootballFixturesResponse.Match>> leagues = new LinkedHashMap<>();
		body.response().stream().sorted(Comparator.comparingLong(match -> match.fixture().timestamp()))
				.forEach(match -> leagues.computeIfAbsent(match.league().id(), key -> new ArrayList<>()).add(match));
		List<FixturesResponse.Competition> competitions = new ArrayList<>();
		for (var matches : leagues.values()) {
			var league = matches.getFirst().league();
			var rows = matches.stream().map(this::mapMatch).toList();
			competitions.add(new FixturesResponse.Competition(league.id(), league.name(), league.country(),
					league.logo(), league.round(), rows, league.season()));
		}
		return new FixturesResponse(competitions, Instant.now(), false);
	}

	private FixturesResponse.Match mapMatch(ApiFootballFixturesResponse.Match match) {
		var fixture = match.fixture();
		var home = match.teams().home();
		var away = match.teams().away();
		return new FixturesResponse.Match(fixture.id(), home.name(), away.name(), home.logo(), away.logo(),
				match.goals() == null ? null : match.goals().home(), match.goals() == null ? null : match.goals().away(),
				Instant.ofEpochSecond(fixture.timestamp()), fixture.status().code(), fixture.status().elapsed(), null,
				home.id(), away.id());
	}

	private FixturesResponse mapGames(ApiSportsGamesResponse body, String sport) {
		Map<Integer, List<ApiSportsGamesResponse.Game>> leagues = new LinkedHashMap<>();
		body.response().stream().sorted(Comparator.comparingLong(ApiSportsGamesResponse.Game::timestamp))
				.forEach(game -> leagues.computeIfAbsent(game.league().id(), key -> new ArrayList<>()).add(game));
		List<FixturesResponse.Competition> competitions = new ArrayList<>();
		for (var games : leagues.values()) {
			var first = games.getFirst();
			var league = first.league();
			var matches = games.stream().map(game -> mapGame(game, sport)).toList();
			competitions.add(new FixturesResponse.Competition(league.id(), league.name(),
					first.country() == null ? null : first.country().name(), league.logo(),
					first.week() == null ? first.stage() : first.week(), matches, league.season()));
		}
		return new FixturesResponse(competitions, Instant.now(), false);
	}

	private FixturesResponse.Match mapGame(ApiSportsGamesResponse.Game game, String sport) {
		var home = game.teams().home();
		var away = game.teams().away();
		var scores = game.scores();
		return new FixturesResponse.Match(game.id(), home.name(), away.name(), home.logo(), away.logo(),
				score(scores, "home", sport), score(scores, "away", sport), Instant.ofEpochSecond(game.timestamp()),
				game.status().code(), null, game.status().timer() == null ? game.timer() : game.status().timer(),
				home.id(), away.id());
	}

	private Integer score(JsonNode scores, String side, String sport) {
		if (scores == null) return null;
		var value = scores.path(side);
		if (sport.equals("basketball")) value = value.path("total");
		return value.isIntegralNumber() ? value.intValue() : null;
	}
}
