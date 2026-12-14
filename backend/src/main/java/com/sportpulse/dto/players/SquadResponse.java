package com.sportpulse.dto.players;

import java.time.Instant;
import java.util.List;

/** A team's squad grouped by position. When message is set, the squad is unavailable and groups is empty. */
public record SquadResponse(String sport, long teamId, List<SquadGroup> groups, String message, Instant updatedAt,
		boolean stale) {

	public record SquadGroup(String key, String label, List<SquadPlayer> players) {
	}

	public record SquadPlayer(long id, String name, Integer number, Integer age, String photo, String position) {
	}
}
