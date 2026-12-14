package com.sportpulse.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.model.CachedProviderResponse;
import com.sportpulse.repository.CachedProviderResponseRepository;

/**
 * Read-through cache for API-Sports calls (US20): a fresh copy is served without a provider request, and an
 * expired copy is served, marked stale, when the provider fails. Errors are never cached.
 */
@Service
public class ProviderCache {

	public record Result(JsonNode body, Instant fetchedAt, boolean stale) {
	}

	private static final Logger log = LoggerFactory.getLogger(ProviderCache.class);
	private final ApiSportsClient client;
	private final CachedProviderResponseRepository repository;
	private final Clock clock;
	private final ObjectMapper mapper = new ObjectMapper();

	@Autowired
	public ProviderCache(ApiSportsClient client, CachedProviderResponseRepository repository) {
		this(client, repository, Clock.systemUTC());
	}

	ProviderCache(ApiSportsClient client, CachedProviderResponseRepository repository, Clock clock) {
		this.client = client;
		this.repository = repository;
		this.clock = clock;
	}

	public Instant now() {
		return clock.instant();
	}

	public Result get(String sport, String path, Map<String, ?> parameters, Function<JsonNode, Duration> ttl)
			throws Exception {
		String key = key(sport, path, parameters);
		CachedProviderResponse cached = null;
		try {
			cached = repository.findById(key).orElse(null);
		} catch (Exception e) {
			log.warn("Provider cache could not be read");
		}
		Instant now = clock.instant();
		if (cached != null && cached.expiresAt().isAfter(now)) {
			var body = parse(cached);
			if (body != null) return new Result(body, cached.fetchedAt(), false);
		}
		JsonNode body;
		try {
			body = client.get(sport, path, parameters);
		} catch (Exception e) {
			var fallback = cached == null ? null : parse(cached);
			if (fallback != null) return new Result(fallback, cached.fetchedAt(), true);
			throw e;
		}
		try {
			repository.save(new CachedProviderResponse(key, mapper.writeValueAsString(body), now,
					now.plus(ttl.apply(body))));
		} catch (Exception e) {
			log.warn("Provider cache could not be saved");
		}
		return new Result(body, now, false);
	}

	static String key(String sport, String path, Map<String, ?> parameters) {
		return sport + ":" + path + "?" + new TreeMap<>(parameters).entrySet().stream()
				.map(entry -> entry.getKey() + "=" + entry.getValue()).collect(Collectors.joining("&"));
	}

	private JsonNode parse(CachedProviderResponse cached) {
		try {
			return mapper.readTree(cached.body());
		} catch (Exception e) {
			log.warn("Cached provider response could not be parsed");
			return null;
		}
	}
}
