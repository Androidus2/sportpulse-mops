package com.sportpulse.dto.players;

import java.time.Instant;
import java.util.List;

/**
 * A player's profile with the statistics of one season. When statsMessage is set, totals is null and
 * competitions is empty: the season's statistics are unavailable.
 */
public record PlayerResponse(String sport, long id, String name, String firstName, String lastName, Integer age,
		String birthDate, String birthPlace, String nationality, String height, String weight, String position,
		String photo, List<Integer> seasons, int season, PlayerStats totals, List<CompetitionStats> competitions,
		String statsMessage, Instant updatedAt, boolean stale) {

	public record PlayerStats(int appearances, int lineups, int minutes, int goals, int assists, int yellowCards,
			int redCards) {
	}

	public record CompetitionStats(String competition, String competitionLogo, String country, Long teamId,
			String team, String teamLogo, PlayerStats stats) {
	}
}
