package com.sportpulse.dto.admin;

import java.time.Instant;
import java.util.List;

public record ApiUsageReport(List<SportUsage> sports, int warningPercent, Instant generatedAt) {

	/**
	 * usedToday is the internal counter (US20); providerUsedToday is what API-Sports /status reports, or null
	 * when /status is unavailable. remaining and percentUsed use the larger of the two.
	 */
	public record SportUsage(String sport, int dailyLimit, boolean limitFromProvider, long usedToday,
			Long providerUsedToday, long remaining, int percentUsed, boolean warning, String providerError,
			List<DayUsage> days) {
	}

	public record DayUsage(String date, long requests) {
	}
}
