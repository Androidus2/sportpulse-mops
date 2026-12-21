package com.sportpulse.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.admin.ApiUsageReport;
import com.sportpulse.dto.admin.ApiUsageReport.DayUsage;
import com.sportpulse.dto.admin.ApiUsageReport.SportUsage;
import com.sportpulse.model.ApiRequestUsage;

@Service
public class ApiUsageReportService {

	static final List<String> SPORTS = List.of("football", "basketball", "hockey");
	static final int DAYS = 7;
	static final int WARNING_PERCENT = 80;
	static final Duration STATUS_CACHE = Duration.ofSeconds(60);
	static final String STATUS_UNAVAILABLE = "Starea API-Sports nu este disponibilă momentan.";
	static final String ACCOUNT_INACTIVE = "Contul API-Sports nu este activ (de exemplu, suspendat).";
	static final String KEY_REJECTED = "Cheia API-Sports a fost refuzată.";
	static final String KEY_MISSING = "Cheia API-Sports nu este configurată.";

	private static final Logger log = LoggerFactory.getLogger(ApiUsageReportService.class);
	private final MongoTemplate mongo;
	private final ApiSportsClient client;
	private final int defaultDailyLimit;
	private final Clock clock;
	private final Map<String, CachedStatus> statusCache = new ConcurrentHashMap<>();

	private record ProviderStatus(Long current, Integer limitDay, String error) {
	}

	private record CachedStatus(ProviderStatus status, Instant expiresAt) {
	}

	@Autowired
	public ApiUsageReportService(MongoTemplate mongo, ApiSportsClient client,
			@Value("${apisports.daily-limit:100}") int defaultDailyLimit) {
		this(mongo, client, defaultDailyLimit, Clock.systemUTC());
	}

	ApiUsageReportService(MongoTemplate mongo, ApiSportsClient client, int defaultDailyLimit, Clock clock) {
		this.mongo = mongo;
		this.client = client;
		this.defaultDailyLimit = defaultDailyLimit;
		this.clock = clock;
	}

	public ApiUsageReport report() {
		LocalDate today = LocalDate.now(clock.withZone(ZoneOffset.UTC));
		List<String> dates = new ArrayList<>();
		for (int offset = DAYS - 1; offset >= 0; offset--) dates.add(today.minusDays(offset).toString());

		Map<String, Long> counts = new HashMap<>();
		for (var usage : mongo.find(Query.query(Criteria.where("date").in(dates)), ApiRequestUsage.class)) {
			counts.merge(usage.date() + ":" + usage.sport(), usage.requests(), Long::sum);
		}

		List<SportUsage> sports = new ArrayList<>();
		for (String sport : SPORTS) {
			var days = dates.stream().map(date -> new DayUsage(date, counts.getOrDefault(date + ":" + sport, 0L)))
					.toList();
			long internal = days.getLast().requests();
			var provider = providerStatus(sport);
			boolean providerLimit = provider.limitDay() != null && provider.limitDay() > 0;
			int limit = providerLimit ? provider.limitDay() : defaultDailyLimit;
			long used = Math.max(internal, provider.current() == null ? 0 : provider.current());
			int percent = limit > 0 ? (int) Math.min(999, Math.round(used * 100.0 / limit)) : 0;
			sports.add(new SportUsage(sport, limit, providerLimit, internal, provider.current(),
					Math.max(0, limit - used), percent, percent >= WARNING_PERCENT, provider.error(), days));
		}
		return new ApiUsageReport(sports, WARNING_PERCENT, clock.instant());
	}

	private ProviderStatus providerStatus(String sport) {
		Instant now = clock.instant();
		var cached = statusCache.get(sport);
		if (cached != null && cached.expiresAt().isAfter(now)) return cached.status();
		var status = fetchStatus(sport);
		statusCache.put(sport, new CachedStatus(status, now.plus(STATUS_CACHE)));
		return status;
	}

	private ProviderStatus fetchStatus(String sport) {
		JsonNode body;
		try {
			body = client.status(sport);
		} catch (ResponseStatusException e) {
			return new ProviderStatus(null, null,
					e.getStatusCode().equals(HttpStatus.SERVICE_UNAVAILABLE) ? KEY_MISSING : STATUS_UNAVAILABLE);
		} catch (Exception e) {
			log.warn("API-Sports status request failed for {} ({})", sport, e.getClass().getSimpleName());
			return new ProviderStatus(null, null, STATUS_UNAVAILABLE);
		}
		var errors = body.path("errors");
		if (errors.isObject() && !errors.isEmpty() || errors.isArray() && !errors.isEmpty()) {
			if (errors.has("access")) return new ProviderStatus(null, null, ACCOUNT_INACTIVE);
			if (errors.has("token")) return new ProviderStatus(null, null, KEY_REJECTED);
			return new ProviderStatus(null, null, STATUS_UNAVAILABLE);
		}
		var requests = body.path("response").path("requests");
		var current = requests.path("current");
		var limit = requests.path("limit_day");
		if (!current.isIntegralNumber() && !limit.isIntegralNumber()) {
			return new ProviderStatus(null, null, STATUS_UNAVAILABLE);
		}
		return new ProviderStatus(current.isIntegralNumber() ? current.longValue() : null,
				limit.isIntegralNumber() ? limit.intValue() : null, null);
	}
}
