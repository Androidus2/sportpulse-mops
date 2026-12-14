package com.sportpulse.service;

import static com.sportpulse.service.Json.number;
import static com.sportpulse.service.Json.text;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sportpulse.dto.players.LineupsResponse;
import com.sportpulse.dto.players.LineupsResponse.Coach;
import com.sportpulse.dto.players.LineupsResponse.LineupPlayer;
import com.sportpulse.dto.players.LineupsResponse.TeamLineup;

@Service
public class LineupsService {

	/** Lineups are published about an hour before kickoff, so an empty answer is asked again soon. */
	static final Duration EMPTY_TTL = Duration.ofMinutes(5);
	static final Duration TTL = Duration.ofHours(6);
	static final String NOT_PUBLISHED = "Formațiile nu sunt disponibile încă";
	static final String ONLY_FOOTBALL = "Formațiile sunt disponibile momentan doar pentru fotbal.";
	static final String PLAN = "Planul API-Sports nu permite accesul la formațiile meciului.";
	static final String UNAVAILABLE = "Formațiile nu pot fi încărcate momentan. Încercați din nou mai târziu.";

	private final ProviderCache cache;

	public LineupsService(ProviderCache cache) {
		this.cache = cache;
	}

	public LineupsResponse getLineups(String sport, long matchId) {
		if (!sport.equals("football")) {
			return new LineupsResponse(sport, matchId, List.of(), ONLY_FOOTBALL, cache.now(), false);
		}
		ProviderCache.Result result;
		try {
			result = cache.get(sport, "/fixtures/lineups", Map.of("fixture", matchId),
					body -> hasStarters(body) ? TTL : EMPTY_TTL);
		} catch (Exception e) {
			throw ProviderErrors.badGateway(e, PLAN, UNAVAILABLE);
		}
		List<TeamLineup> teams = new ArrayList<>();
		for (var item : result.body().path("response")) {
			var startXI = players(item.path("startXI"), true);
			if (startXI.isEmpty()) continue;
			var team = item.path("team");
			var coach = item.path("coach");
			teams.add(new TeamLineup(Json.id(team.path("id")), text(team.path("name")), text(team.path("logo")),
					text(item.path("formation")),
					text(coach.path("name")) == null ? null
							: new Coach(Json.id(coach.path("id")), text(coach.path("name")), text(coach.path("photo"))),
					startXI, players(item.path("substitutes"), false)));
		}
		return new LineupsResponse(sport, matchId, teams, teams.isEmpty() ? NOT_PUBLISHED : null,
				result.fetchedAt(), result.stale());
	}

	private static boolean hasStarters(JsonNode body) {
		for (var item : body.path("response")) {
			if (!item.path("startXI").isEmpty()) return true;
		}
		return false;
	}

	private static List<LineupPlayer> players(JsonNode list, boolean starters) {
		List<LineupPlayer> players = new ArrayList<>();
		for (var entry : list) {
			var player = entry.path("player");
			String name = text(player.path("name"));
			if (name == null) continue;
			String grid = starters ? text(player.path("grid")) : null;
			if (grid != null && !grid.matches("\\d+:\\d+")) grid = null;
			players.add(new LineupPlayer(Json.id(player.path("id")), name, number(player.path("number")),
					FootballPositions.label(text(player.path("pos"))), grid));
		}
		return players;
	}
}
