package com.sportpulse.dto.teams;

import java.time.Instant;
import java.util.List;

public record TeamResponse(String sport, long id, String name, String logo, String country, Integer founded,
		String venue, String venueCity, List<TeamMatch> lastResults, List<TeamMatch> nextMatches,
		String resultsError, String fixturesError, Instant updatedAt, boolean stale) {

	public TeamResponse asStale() {
		return new TeamResponse(sport, id, name, logo, country, founded, venue, venueCity, lastResults, nextMatches,
				resultsError, fixturesError, updatedAt, true);
	}

	public boolean complete() {
		return resultsError == null && fixturesError == null;
	}

	/** One match seen from this team's side: goalsFor are the team's own points or goals. */
	public record TeamMatch(long id, Instant kickoff, String competition, Long opponentId, String opponent,
			String opponentLogo, boolean home, Integer goalsFor, Integer goalsAgainst, String outcome,
			String status) {
	}
}
