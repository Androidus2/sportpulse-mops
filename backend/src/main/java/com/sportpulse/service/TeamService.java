package com.sportpulse.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.teams.TeamResponse;
import com.sportpulse.dto.teams.TeamResponse.TeamMatch;
import com.sportpulse.model.CachedTeam;
import com.sportpulse.repository.CachedTeamRepository;

@Service
public class TeamService {

	static final int MATCH_COUNT = 5;
	static final Duration TTL = Duration.ofHours(1);
	static final Duration PARTIAL_TTL = Duration.ofMinutes(10);
	static final String RESULTS_UNAVAILABLE = "Ultimele rezultate nu sunt disponibile momentan.";
	static final String FIXTURES_UNAVAILABLE = "Următoarele meciuri nu sunt disponibile momentan.";
	static final String PLAN_RESULTS = "Planul API-Sports nu permite accesul la ultimele rezultate ale echipei.";
	static final String PLAN_FIXTURES = "Planul API-Sports nu permite accesul la următoarele meciuri ale echipei.";

	private static final Logger log = LoggerFactory.getLogger(TeamService.class);
	private static final Set<String> FINISHED = Set.of("FT", "AET", "PEN", "AOT", "AP", "AW");
	private static final Set<String> NOT_STARTED = Set.of("NS", "TBD");

	private final ApiSportsClient client;
	private final CachedTeamRepository repository;
	private final Clock clock;

	@Autowired
	public TeamService(ApiSportsClient client, CachedTeamRepository repository) {
		this(client, repository, Clock.systemUTC());
	}

	TeamService(ApiSportsClient client, CachedTeamRepository repository, Clock clock) {
		this.client = client;
		this.repository = repository;
		this.clock = clock;
	}

	public TeamResponse getTeam(String sport, long id) {
		String key = "team:" + sport + ":" + id;
		CachedTeam cached = null;
		try {
			cached = repository.findById(key).orElse(null);
		} catch (Exception e) {
			log.warn("Team cache could not be read");
		}
		Instant now = clock.instant();
		if (cached != null && cached.expiresAt().isAfter(now)) return cached.data();

		JsonNode info;
		try {
			var teams = client.get(sport, "/teams", Map.of("id", id)).path("response");
			if (teams.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Echipa nu a fost găsită.");
			info = teams.get(0);
		} catch (Exception e) {
			if (e instanceof ResponseStatusException error && error.getStatusCode().value() == 404) throw error;
			if (cached != null) return cached.data().asStale();
			if (e instanceof ResponseStatusException error) throw error;
			log.warn("Team request failed ({})", e.getClass().getSimpleName());
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Datele echipei nu sunt disponibile momentan. Încercați din nou mai târziu.");
		}

		var response = sport.equals("football") ? football(id, info, now) : otherSport(sport, id, info, now);
		if (!response.complete() && cached != null && cached.data().complete()) {
			return cached.data().asStale();
		}
		try {
			repository.save(new CachedTeam(key, response, now.plus(response.complete() ? TTL : PARTIAL_TTL)));
		} catch (Exception e) {
			log.warn("Team cache could not be saved");
		}
		return response;
	}

	private TeamResponse football(long id, JsonNode info, Instant now) {
		var team = info.path("team");
		var venue = info.path("venue");
		List<TeamMatch> last = List.of();
		List<TeamMatch> next = List.of();
		String resultsError = null;
		String fixturesError = null;
		try {
			last = matches("football", id, client.get("football", "/fixtures", Map.of("team", id, "last", MATCH_COUNT)))
					.stream().filter(match -> match.outcome() != null)
					.sorted(Comparator.comparing(TeamMatch::kickoff).reversed()).limit(MATCH_COUNT).toList();
		} catch (Exception e) {
			resultsError = sectionError(e, PLAN_RESULTS, RESULTS_UNAVAILABLE);
		}
		try {
			next = matches("football", id, client.get("football", "/fixtures", Map.of("team", id, "next", MATCH_COUNT)))
					.stream().sorted(Comparator.comparing(TeamMatch::kickoff)).limit(MATCH_COUNT).toList();
		} catch (Exception e) {
			fixturesError = sectionError(e, PLAN_FIXTURES, FIXTURES_UNAVAILABLE);
		}
		return new TeamResponse("football", id, text(team.path("name")), text(team.path("logo")),
				text(team.path("country")), number(team.path("founded")), text(venue.path("name")),
				text(venue.path("city")), last, next, resultsError, fixturesError, now, false);
	}

	private TeamResponse otherSport(String sport, long id, JsonNode info, Instant now) {
		List<TeamMatch> last = List.of();
		List<TeamMatch> next = List.of();
		String resultsError = null;
		String fixturesError = null;
		try {
			var games = matches(sport, id, client.get(sport, "/games", Map.of("team", id, "season", season(sport, now))));
			last = games.stream().filter(match -> match.outcome() != null)
					.sorted(Comparator.comparing(TeamMatch::kickoff).reversed()).limit(MATCH_COUNT).toList();
			next = games.stream().filter(match -> NOT_STARTED.contains(match.status()) && match.kickoff().isAfter(now))
					.sorted(Comparator.comparing(TeamMatch::kickoff)).limit(MATCH_COUNT).toList();
		} catch (Exception e) {
			resultsError = sectionError(e, PLAN_RESULTS, RESULTS_UNAVAILABLE);
			fixturesError = sectionError(e, PLAN_FIXTURES, FIXTURES_UNAVAILABLE);
		}
		var country = info.path("country");
		return new TeamResponse(sport, id, text(info.path("name")), text(info.path("logo")),
				country.isObject() ? text(country.path("name")) : text(country), number(info.path("founded")),
				text(info.path("arena").path("name")), text(info.path("arena").path("city")), last, next,
				resultsError, fixturesError, now, false);
	}

	/** Basketball seasons are written "2025-2026"; hockey uses the starting year. Seasons start in autumn. */
	static String season(String sport, Instant now) {
		var date = LocalDate.ofInstant(now, ZoneOffset.UTC);
		int start = date.getMonthValue() >= 8 ? date.getYear() : date.getYear() - 1;
		return sport.equals("basketball") ? start + "-" + (start + 1) : String.valueOf(start);
	}

	private List<TeamMatch> matches(String sport, long teamId, JsonNode body) {
		List<TeamMatch> result = new ArrayList<>();
		for (var item : body.path("response")) {
			boolean football = sport.equals("football");
			var fixture = football ? item.path("fixture") : item;
			var timestamp = fixture.path("timestamp");
			if (!timestamp.isIntegralNumber()) continue;
			var home = item.path("teams").path("home");
			var away = item.path("teams").path("away");
			boolean isHome = home.path("id").asLong() == teamId;
			if (!isHome && away.path("id").asLong() != teamId) continue;
			var scores = football ? item.path("goals") : item.path("scores");
			Integer homeScore = score(scores.path("home"), sport);
			Integer awayScore = score(scores.path("away"), sport);
			String status = text(fixture.path("status").path("short"));
			Integer own = isHome ? homeScore : awayScore;
			Integer other = isHome ? awayScore : homeScore;
			String outcome = null;
			if (status != null && FINISHED.contains(status) && own != null && other != null) {
				outcome = own > other ? "W" : own.equals(other) ? "D" : "L";
			}
			var opponent = isHome ? away : home;
			long opponentId = opponent.path("id").asLong();
			result.add(new TeamMatch(football ? fixture.path("id").asLong() : item.path("id").asLong(),
					Instant.ofEpochSecond(timestamp.longValue()), text(item.path("league").path("name")),
					opponentId > 0 ? opponentId : null, text(opponent.path("name")), text(opponent.path("logo")),
					isHome, own, other, outcome, status == null ? "UNKNOWN" : status));
		}
		return result;
	}

	private static String sectionError(Exception e, String planMessage, String fallback) {
		if (e instanceof ResponseStatusException error && error.getReason() != null) {
			return error.getReason().startsWith("Planul API-Sports") ? planMessage : error.getReason();
		}
		log.warn("Team section request failed ({})", e.getClass().getSimpleName());
		return fallback;
	}

	private static Integer score(JsonNode value, String sport) {
		if (sport.equals("basketball")) value = value.path("total");
		return value.isIntegralNumber() ? value.intValue() : null;
	}

	private static Integer number(JsonNode value) {
		return value.isIntegralNumber() ? value.intValue() : null;
	}

	private static String text(JsonNode value) {
		return value.isValueNode() && !value.isNull() && !value.asText().isBlank() ? value.asText() : null;
	}
}
