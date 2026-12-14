package com.sportpulse.dto.players;

import java.time.Instant;
import java.util.List;

/** Both teams' lineups for a match. When message is set, the lineups are unavailable and teams is empty. */
public record LineupsResponse(String sport, long matchId, List<TeamLineup> teams, String message, Instant updatedAt,
		boolean stale) {

	public record TeamLineup(Long teamId, String team, String logo, String formation, Coach coach,
			List<LineupPlayer> startXI, List<LineupPlayer> substitutes) {
	}

	public record Coach(Long id, String name, String photo) {
	}

	/** grid is API-Football's "row:column" place on the pitch (row 1 is the goalkeeper); null for substitutes. */
	public record LineupPlayer(Long id, String name, Integer number, String position, String grid) {
	}
}
