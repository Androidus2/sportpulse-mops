package com.sportpulse.service;

import static com.sportpulse.service.Json.number;
import static com.sportpulse.service.Json.text;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.sportpulse.dto.players.SquadResponse;
import com.sportpulse.dto.players.SquadResponse.SquadGroup;
import com.sportpulse.dto.players.SquadResponse.SquadPlayer;

@Service
public class SquadService {

	static final Duration TTL = Duration.ofHours(24);
	static final String ONLY_FOOTBALL = "Lotul de jucători este disponibil momentan doar pentru fotbal.";
	static final String EMPTY = "Lotul echipei nu este disponibil.";
	static final String PLAN = "Planul API-Sports nu permite accesul la lotul echipei.";
	static final String UNAVAILABLE = "Lotul echipei nu este disponibil momentan. Încercați din nou mai târziu.";

	private static final Comparator<SquadPlayer> BY_NUMBER = Comparator
			.comparing(SquadPlayer::number, Comparator.nullsLast(Comparator.naturalOrder()))
			.thenComparing(SquadPlayer::name, Comparator.nullsLast(Comparator.naturalOrder()));

	private final ProviderCache cache;

	public SquadService(ProviderCache cache) {
		this.cache = cache;
	}

	public SquadResponse getSquad(String sport, long teamId) {
		if (!sport.equals("football")) {
			return new SquadResponse(sport, teamId, List.of(), ONLY_FOOTBALL, cache.now(), false);
		}
		ProviderCache.Result result;
		try {
			result = cache.get(sport, "/players/squads", Map.of("team", teamId), body -> TTL);
		} catch (Exception e) {
			throw ProviderErrors.badGateway(e, PLAN, UNAVAILABLE);
		}
		Map<FootballPositions.Group, List<SquadPlayer>> grouped = new LinkedHashMap<>();
		FootballPositions.ORDER.forEach(group -> grouped.put(group, new ArrayList<>()));
		for (var team : result.body().path("response")) {
			for (var player : team.path("players")) {
				var id = Json.id(player.path("id"));
				String name = text(player.path("name"));
				if (id == null || name == null) continue;
				String position = text(player.path("position"));
				grouped.get(FootballPositions.classify(position)).add(new SquadPlayer(id, name,
						number(player.path("number")), number(player.path("age")), text(player.path("photo")),
						FootballPositions.label(position)));
			}
		}
		var groups = grouped.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
				.map(entry -> new SquadGroup(entry.getKey().key(), entry.getKey().label(),
						entry.getValue().stream().sorted(BY_NUMBER).toList()))
				.toList();
		return new SquadResponse(sport, teamId, groups, groups.isEmpty() ? EMPTY : null, result.fetchedAt(),
				result.stale());
	}
}
