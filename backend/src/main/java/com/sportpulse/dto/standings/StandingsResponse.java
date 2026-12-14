package com.sportpulse.dto.standings;

import java.util.List;
import java.time.Instant;

public record StandingsResponse(
		List<StandingsTable> standings,
		Instant updatedAt,
		boolean stale
) {
	public StandingsResponse asStale() {
		return new StandingsResponse(standings, updatedAt, true);
	}
	public record StandingsTable(
			String name,
			String country,
			String group,
			List<StandingRow> rows,
			Integer leagueId,
			Integer season
	) {
	}

	public record StandingRow(
			int position,
			String team,
			String mark,
			Integer played,
			Integer won,
			Integer drawn,
			Integer lost,
			Integer goalsFor,
			Integer goalsAgainst,
			Integer goalDiff,
			Integer points,
			List<String> form,
			String zone,
			Integer teamId
	) {
	}
}
