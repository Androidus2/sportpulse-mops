package com.sportpulse.service;

import static com.sportpulse.service.Json.number;
import static com.sportpulse.service.Json.text;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.sportpulse.dto.players.PlayerResponse;
import com.sportpulse.dto.players.PlayerResponse.CompetitionStats;
import com.sportpulse.dto.players.PlayerResponse.PlayerStats;

@Service
public class PlayerService {

	static final Duration PROFILE_TTL = Duration.ofHours(24);
	static final Duration CURRENT_SEASON_TTL = Duration.ofHours(1);
	static final Duration PAST_SEASON_TTL = Duration.ofHours(24);
	static final String NOT_FOUND = "Jucătorul nu a fost găsit.";
	static final String UNKNOWN_SEASON = "Sezonul selectat nu este disponibil pentru acest jucător.";
	static final String PROFILE_PLAN = "Planul API-Sports nu permite accesul la profilul jucătorului.";
	static final String PROFILE_UNAVAILABLE = "Profilul jucătorului nu este disponibil momentan. Încercați din nou mai târziu.";
	static final String STATS_UNAVAILABLE = "Statisticile nu sunt disponibile momentan. Încercați din nou mai târziu.";

	private static final java.util.regex.Pattern PLAN_SEASONS = java.util.regex.Pattern
			.compile("Sezoane disponibile: (\\d{4})–(\\d{4})");

	private final ProviderCache cache;

	public PlayerService(ProviderCache cache) {
		this.cache = cache;
	}

	public PlayerResponse getPlayer(String sport, long id, Integer requestedSeason) {
		List<ProviderCache.Result> results = new ArrayList<>();

		JsonNode profile = null;
		Exception profileError = null;
		try {
			var result = cache.get(sport, "/players/profiles", Map.of("player", id), body -> PROFILE_TTL);
			results.add(result);
			profile = first(result.body()).path("player");
		} catch (Exception e) {
			profileError = e;
		}

		List<Integer> seasons = List.of();
		try {
			var result = cache.get(sport, "/players/seasons", Map.of("player", id), body -> PROFILE_TTL);
			results.add(result);
			List<Integer> found = new ArrayList<>();
			result.body().path("response").forEach(value -> {
				var season = number(value);
				if (season != null && !found.contains(season)) found.add(season);
			});
			seasons = found.stream().sorted(Comparator.reverseOrder()).toList();
		} catch (Exception e) {
			// Without the list the current season is still asked for; the selector then offers only that one.
		}

		int current = currentSeason(cache.now());
		int chosen;
		if (requestedSeason != null) {
			if (!seasons.isEmpty() && !seasons.contains(requestedSeason)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, UNKNOWN_SEASON);
			}
			chosen = requestedSeason;
		} else {
			chosen = seasons.stream().filter(value -> value <= current).findFirst()
					.orElse(seasons.isEmpty() ? current : seasons.get(seasons.size() - 1));
		}
		if (seasons.isEmpty()) seasons = List.of(chosen);

		JsonNode statsEntry = null;
		String statsMessage = null;
		int season = chosen;
		try {
			statsEntry = stats(sport, id, season, current, results);
		} catch (Exception e) {
			var allowed = planSeasons(e);
			// The free plan only covers a few past seasons: by default, show the newest one it allows.
			var fallback = requestedSeason != null || allowed == null ? null
					: seasons.stream().filter(value -> value >= allowed[0] && value <= allowed[1]).findFirst()
							.orElse(null);
			if (fallback != null) {
				season = fallback;
				try {
					statsEntry = stats(sport, id, season, current, results);
				} catch (Exception retry) {
					statsMessage = statsError(retry, season);
				}
			} else {
				statsMessage = statsError(e, season);
			}
		}

		var info = profile != null && !profile.isMissingNode() ? profile
				: statsEntry != null ? statsEntry.path("player") : null;
		if (info == null || info.isMissingNode()) {
			if (profileError != null) throw ProviderErrors.badGateway(profileError, PROFILE_PLAN, PROFILE_UNAVAILABLE);
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND);
		}

		List<CompetitionStats> competitions = new ArrayList<>();
		String statsPosition = null;
		if (statsEntry != null) {
			for (var line : statsEntry.path("statistics")) {
				var games = line.path("games");
				if (statsPosition == null) statsPosition = text(games.path("position"));
				var stats = stats(line);
				if (stats.appearances() == 0 && stats.minutes() == 0) continue;
				var league = line.path("league");
				var team = line.path("team");
				competitions.add(new CompetitionStats(text(league.path("name")), text(league.path("logo")),
						text(league.path("country")), Json.id(team.path("id")), text(team.path("name")),
						text(team.path("logo")), stats));
			}
			if (competitions.isEmpty()) {
				statsMessage = "Nu există statistici pentru sezonul " + label(season) + ".";
			}
		}
		PlayerStats totals = competitions.isEmpty() ? null : total(competitions);
		String position = text(info.path("position"));
		if (position == null) position = statsPosition;

		var birth = info.path("birth");
		String birthPlace = Stream.of(text(birth.path("place")), text(birth.path("country")))
				.filter(value -> value != null).reduce((a, b) -> a + ", " + b).orElse(null);
		Instant updatedAt = results.stream().map(ProviderCache.Result::fetchedAt).min(Comparator.naturalOrder())
				.orElse(cache.now());
		boolean stale = results.stream().anyMatch(ProviderCache.Result::stale);
		return new PlayerResponse(sport, id, text(info.path("name")), text(info.path("firstname")),
				text(info.path("lastname")), number(info.path("age")), text(birth.path("date")), birthPlace,
				text(info.path("nationality")), text(info.path("height")), text(info.path("weight")),
				FootballPositions.label(position) != null ? FootballPositions.label(position) : position,
				text(info.path("photo")), seasons, season, totals, competitions, statsMessage, updatedAt, stale);
	}

	private JsonNode stats(String sport, long id, int season, int current, List<ProviderCache.Result> results)
			throws Exception {
		var result = cache.get(sport, "/players", Map.of("id", id, "season", season),
				body -> season < current ? PAST_SEASON_TTL : CURRENT_SEASON_TTL);
		results.add(result);
		return first(result.body());
	}

	private static String statsError(Exception e, int season) {
		var allowed = planSeasons(e);
		String range = allowed == null ? ""
				: " Sezoane disponibile în plan: " + label(allowed[0]) + " – " + label(allowed[1]) + ".";
		return ProviderErrors.message(e,
				"Planul API-Sports nu permite accesul la statisticile din sezonul " + label(season) + "." + range,
				STATS_UNAVAILABLE);
	}

	/** The [first, last] seasons a plan refusal says are allowed, or null. */
	static int[] planSeasons(Exception e) {
		if (!(e instanceof ResponseStatusException error) || error.getReason() == null) return null;
		var match = PLAN_SEASONS.matcher(error.getReason());
		return match.find() ? new int[] { Integer.parseInt(match.group(1)), Integer.parseInt(match.group(2)) } : null;
	}

	/** API-Football names a season by its starting year; European seasons start in July. */
	static int currentSeason(Instant now) {
		var date = LocalDate.ofInstant(now, ZoneOffset.UTC);
		return date.getMonthValue() >= 7 ? date.getYear() : date.getYear() - 1;
	}

	private static String label(int season) {
		return season + "/" + (season + 1);
	}

	private static JsonNode first(JsonNode body) {
		var response = body.path("response");
		return response.isEmpty() ? com.fasterxml.jackson.databind.node.MissingNode.getInstance() : response.get(0);
	}

	private static PlayerStats stats(JsonNode line) {
		var games = line.path("games");
		var goals = line.path("goals");
		var cards = line.path("cards");
		return new PlayerStats(zero(games.path("appearences")), zero(games.path("lineups")),
				zero(games.path("minutes")), zero(goals.path("total")), zero(goals.path("assists")),
				zero(cards.path("yellow")), zero(cards.path("red")) + zero(cards.path("yellowred")));
	}

	private static PlayerStats total(List<CompetitionStats> competitions) {
		int appearances = 0, lineups = 0, minutes = 0, goals = 0, assists = 0, yellow = 0, red = 0;
		for (var competition : competitions) {
			var stats = competition.stats();
			appearances += stats.appearances();
			lineups += stats.lineups();
			minutes += stats.minutes();
			goals += stats.goals();
			assists += stats.assists();
			yellow += stats.yellowCards();
			red += stats.redCards();
		}
		return new PlayerStats(appearances, lineups, minutes, goals, assists, yellow, red);
	}

	private static int zero(JsonNode value) {
		var number = number(value);
		return number == null ? 0 : number;
	}
}
