package com.sportpulse.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.apifootball.ApiFootballStandingsResponse;
import com.sportpulse.dto.standings.StandingsResponse;
import com.sportpulse.model.CachedStandings;
import com.sportpulse.repository.CachedStandingsRepository;

@Service
public class StandingsService {

	private static final Logger log = LoggerFactory.getLogger(StandingsService.class);
	private final ApiSportsClient client;
	private final CachedStandingsRepository cacheRepository;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public StandingsService(ApiSportsClient client, CachedStandingsRepository cacheRepository) {
		this.client = client;
		this.cacheRepository = cacheRepository;
	}

	public StandingsResponse getStandings(String sport, String leagueId, String season) {
		String key = "standings:" + sport + ":" + leagueId + ":" + season;
		CachedStandings cached = null;
		try {
			cached = cacheRepository.findById(key).orElse(null);
		} catch (Exception e) {
			log.warn("Standings cache could not be read");
		}
		if (cached != null && cached.expiresAt().isAfter(Instant.now())) return cached.data();

		StandingsResponse response;
		try {
			var root = client.get(sport, "/standings", Map.of("league", leagueId, "season", season));
			var tables = sport.equals("football") ? mapFootball(root) : mapGames(root, sport, season);
			response = new StandingsResponse(tables, Instant.now(), false);
		} catch (Exception e) {
			if (cached != null) return cached.data().asStale();
			if (e instanceof ResponseStatusException error) throw error;
			log.warn("Standings request failed ({})", e.getClass().getSimpleName());
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Clasamentul nu este disponibil momentan. Încercați din nou mai târziu.");
		}
		try {
			cacheRepository.save(new CachedStandings(key, response, Instant.now().plus(6, ChronoUnit.HOURS)));
		} catch (Exception e) {
			log.warn("Standings cache could not be saved");
		}
		return response;
	}

	private List<StandingsResponse.StandingsTable> mapFootball(JsonNode root) throws Exception {
		var body = objectMapper.treeToValue(root, ApiFootballStandingsResponse.class);
		List<StandingsResponse.StandingsTable> tables = new ArrayList<>();
		for (var wrapper : body.response()) {
			var league = wrapper.league();
			if (league == null || league.standings() == null) {
				throw new IllegalStateException("Incomplete standings response");
			}
			for (List<ApiFootballStandingsResponse.Standing> groupStandings : league.standings()) {
				var rows = groupStandings.stream().map(this::mapStanding).sorted(Comparator.comparingInt(StandingsResponse.StandingRow::position)).toList();
				String groupName = groupStandings.isEmpty() ? null : groupStandings.getFirst().group();
				tables.add(new StandingsResponse.StandingsTable(league.name(), league.country(), groupName, rows,
						league.id(), league.season()));
			}
		}
		return tables;
	}

	private List<StandingsResponse.StandingsTable> mapGames(JsonNode root, String sport, String season) {
		Map<String, List<JsonNode>> groups = new LinkedHashMap<>();
		for (var entry : root.path("response")) {
			if (entry.isArray()) {
				entry.forEach(row -> addToGroup(groups, row));
			} else {
				addToGroup(groups, entry);
			}
		}
		boolean basketball = sport.equals("basketball");
		return groups.entrySet().stream().map(group -> {
			var first = group.getValue().getFirst();
			var rows = group.getValue().stream().map(row -> mapGameStanding(row, basketball))
					.sorted(Comparator.comparingInt(StandingsResponse.StandingRow::position)).toList();
			return new StandingsResponse.StandingsTable(Json.text(first.path("league").path("name")),
					Json.text(first.path("country").path("name")), group.getKey(), rows,
					Json.number(first.path("league").path("id")), Integer.parseInt(season.substring(0, 4)));
		}).toList();
	}

	private void addToGroup(Map<String, List<JsonNode>> groups, JsonNode row) {
		if (!row.path("team").isObject() || row.path("position").asInt() <= 0) {
			throw new IllegalStateException("Incomplete standings row");
		}
		var group = row.path("group");
		String name = Json.text(group.isObject() ? group.path("name") : group);
		if (name == null) name = Json.text(row.path("stage"));
		groups.computeIfAbsent(name, key -> new ArrayList<>()).add(row);
	}

	private StandingsResponse.StandingRow mapGameStanding(JsonNode row, boolean basketball) {
		var team = row.path("team");
		String name = team.path("name").asText("—");
		var games = row.path("games");
		var scoring = row.path(basketball ? "points" : "goals");
		Integer scored = Json.number(scoring.path("for"));
		Integer conceded = Json.number(scoring.path("against"));
		return new StandingsResponse.StandingRow(row.path("position").asInt(), name, mark(name),
				Json.number(games.path("played")), gameCount(games.path("win")), Json.number(games.path("draw")),
				gameCount(games.path("lose")), scored, conceded,
				scored != null && conceded != null ? scored - conceded : null,
				Json.number(row.path("points")), parseForm(Json.text(row.path("form"))),
				mapZone(Json.text(row.path("description"))), Json.number(team.path("id")));
	}

	private Integer gameCount(JsonNode value) {
		return Json.number(value.isObject() ? value.path("total") : value);
	}

	private String mark(String teamName) {
		return teamName.substring(0, Math.min(3, teamName.length())).toUpperCase(java.util.Locale.ROOT);
	}

	private StandingsResponse.StandingRow mapStanding(ApiFootballStandingsResponse.Standing standing) {
		String teamName = standing.team() != null ? standing.team().name() : "";
		String mark = mark(teamName);
		int played = standing.all() != null ? standing.all().played() : 0;
		int won = standing.all() != null ? standing.all().win() : 0;
		int drawn = standing.all() != null ? standing.all().draw() : 0;
		int lost = standing.all() != null ? standing.all().lose() : 0;
		int goalsFor = standing.all() != null && standing.all().goals() != null ? standing.all().goals().forGoals() : 0;
		int goalsAgainst = standing.all() != null && standing.all().goals() != null ? standing.all().goals().against() : 0;
		int goalDiff = standing.goalsDiff();
		int points = standing.points();
		List<String> form = parseForm(standing.form());
		String zone = mapZone(standing.description());
		return new StandingsResponse.StandingRow(standing.rank(), teamName, mark, played, won, drawn, lost, goalsFor,
				goalsAgainst, goalDiff, points, form, zone,
				standing.team() != null && standing.team().id() > 0 ? standing.team().id() : null);
	}

	private List<String> parseForm(String form) {
		if (form == null || form.isBlank()) {
			return List.of();
		}
		List<String> result = new ArrayList<>();
		for (char c : form.toCharArray()) {
			if (c == 'W' || c == 'w') {
				result.add("W");
			} else if (c == 'D' || c == 'd') {
				result.add("D");
			} else if (c == 'L' || c == 'l') {
				result.add("L");
			}
			if (result.size() >= 5) {
				break;
			}
		}
		return result;
	}

	private String mapZone(String description) {
		if (description == null) {
			return null;
		}
		String desc = description.toLowerCase();
		if (desc.contains("champions") || desc.contains("promotion") || desc.contains("1st")) {
			return "champions";
		}
		if (desc.contains("europa") || desc.contains("conference") || desc.contains("uefa")) {
			return "europa";
		}
		if (desc.contains("relegat") || desc.contains("play-out") || desc.contains("down")) {
			return "relegation";
		}
		return null;
	}
}
