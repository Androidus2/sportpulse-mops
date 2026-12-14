package com.sportpulse.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.dto.settings.SiteSettings;
import com.sportpulse.dto.settings.SiteSettings.Popular;
import com.sportpulse.dto.settings.SiteSettings.SportState;
import com.sportpulse.model.PopularCompetition;
import com.sportpulse.model.SportSetting;

/**
 * Sports shown and popular competitions, set by admins. Read on every request with a short cache that each
 * change clears, so changes apply without a redeploy.
 */
@Service
public class ContentSettingsService {

	public static final List<String> SPORTS = List.of("football", "basketball", "hockey");
	public static final String SPORT_DISABLED = "Sportul nu este disponibil momentan.";
	static final Duration CACHE = Duration.ofSeconds(30);
	static final int MAX_POPULAR = 50;

	private static final Logger log = LoggerFactory.getLogger(ContentSettingsService.class);
	private final MongoTemplate mongo;
	private final Clock clock;
	private volatile SiteSettings cached;
	private volatile Instant cachedUntil = Instant.MIN;

	@Autowired
	public ContentSettingsService(MongoTemplate mongo) {
		this(mongo, Clock.systemUTC());
	}

	ContentSettingsService(MongoTemplate mongo, Clock clock) {
		this.mongo = mongo;
		this.clock = clock;
	}

	public SiteSettings settings() {
		Instant now = clock.instant();
		var current = cached;
		if (current != null && now.isBefore(cachedUntil)) return current;
		try {
			current = load();
		} catch (RuntimeException e) {
			log.warn("Content settings could not be read ({})", e.getClass().getSimpleName());
			return current != null ? current : defaults();
		}
		cached = current;
		cachedUntil = now.plus(CACHE);
		return current;
	}

	public boolean isEnabled(String sport) {
		return settings().sports().stream().anyMatch(state -> state.id().equals(sport) && state.enabled());
	}

	/** Throws 404 for a sport an admin has turned off, before any API-Sports request is made. */
	public void requireEnabled(String sport) {
		if (SPORTS.contains(sport) && !isEnabled(sport)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, SPORT_DISABLED);
		}
	}

	public SiteSettings setSportEnabled(String sport, Boolean enabled) {
		if (!SPORTS.contains(sport) || enabled == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Setare invalidă.");
		}
		var fresh = load();
		boolean othersEnabled = fresh.sports().stream().anyMatch(state -> !state.id().equals(sport) && state.enabled());
		if (!enabled && !othersEnabled) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Cel puțin un sport trebuie să rămână activ.");
		}
		mongo.upsert(Query.query(Criteria.where("_id").is(sport)),
				new Update().set("enabled", enabled).set("updatedAt", clock.instant()), SportSetting.class);
		return refresh();
	}

	public SiteSettings addPopular(String sport, long competitionId, String name) {
		String cleanName = name == null ? "" : name.trim();
		if (!SPORTS.contains(sport) || competitionId <= 0 || cleanName.isEmpty() || cleanName.length() > 120) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Competiție invalidă.");
		}
		var key = Query.query(Criteria.where("_id").is(sport + ":" + competitionId));
		if (!mongo.exists(key, PopularCompetition.class)
				&& mongo.count(new Query(), PopularCompetition.class) >= MAX_POPULAR) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Pot fi cel mult " + MAX_POPULAR + " de competiții populare.");
		}
		mongo.upsert(key, new Update().set("sport", sport).set("competitionId", competitionId).set("name", cleanName)
				.setOnInsert("createdAt", clock.instant()), PopularCompetition.class);
		return refresh();
	}

	public SiteSettings removePopular(String sport, long competitionId) {
		mongo.remove(Query.query(Criteria.where("_id").is(sport + ":" + competitionId)), PopularCompetition.class);
		return refresh();
	}

	private SiteSettings refresh() {
		cachedUntil = Instant.MIN;
		return settings();
	}

	private SiteSettings load() {
		Map<String, Boolean> enabled = new HashMap<>();
		for (var setting : mongo.findAll(SportSetting.class)) enabled.put(setting.id(), setting.enabled());
		List<SportState> sports = new ArrayList<>();
		for (String sport : SPORTS) sports.add(new SportState(sport, enabled.getOrDefault(sport, true)));
		var popular = mongo.find(new Query().with(Sort.by(Sort.Direction.ASC, "createdAt")), PopularCompetition.class)
				.stream().map(item -> new Popular(item.sport(), item.competitionId(), item.name())).toList();
		return new SiteSettings(sports, popular);
	}

	private static SiteSettings defaults() {
		return new SiteSettings(SPORTS.stream().map(sport -> new SportState(sport, true)).toList(), List.of());
	}
}
