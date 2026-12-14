package com.sportpulse.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.model.Favorite;

@Service
public class FavoritesService {

	public static final Set<String> TYPES = Set.of("team", "competition");
	public static final Set<String> SPORTS = Set.of("football", "basketball", "hockey");
	static final int MAX_FAVORITES = 200;
	static final String INVALID = "Favorit invalid.";

	private static final Logger log = LoggerFactory.getLogger(FavoritesService.class);
	private final MongoTemplate mongo;
	private final Clock clock;
	private volatile boolean indexReady;

	@Autowired
	public FavoritesService(MongoTemplate mongo) {
		this(mongo, Clock.systemUTC());
	}

	FavoritesService(MongoTemplate mongo, Clock clock) {
		this.mongo = mongo;
		this.clock = clock;
	}

	public List<Favorite> list(String userId) {
		var query = Query.query(Criteria.where("userId").is(userId))
				.with(Sort.by(Sort.Direction.ASC, "type", "name"));
		return mongo.find(query, Favorite.class);
	}

	public Favorite add(String userId, String type, String sport, long itemId, String name, String logo) {
		validateKey(type, sport, itemId);
		String cleanName = name == null ? "" : name.trim();
		if (cleanName.isEmpty() || cleanName.length() > 120) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID);
		}
		String cleanLogo = logo == null || logo.isBlank() ? null : logo.trim();
		if (cleanLogo != null && (!cleanLogo.startsWith("https://") || cleanLogo.length() > 500)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID);
		}
		ensureIndex();
		var key = key(userId, type, sport, itemId);
		if (!mongo.exists(key, Favorite.class)
				&& mongo.count(Query.query(Criteria.where("userId").is(userId)), Favorite.class) >= MAX_FAVORITES) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Ați atins limita de " + MAX_FAVORITES + " de favorite.");
		}
		var update = new Update().set("name", cleanName).set("logo", cleanLogo)
				.setOnInsert("createdAt", Instant.now(clock));
		return mongo.findAndModify(key, update, FindAndModifyOptions.options().upsert(true).returnNew(true),
				Favorite.class);
	}

	public void remove(String userId, String type, String sport, long itemId) {
		validateKey(type, sport, itemId);
		mongo.remove(key(userId, type, sport, itemId), Favorite.class);
	}

	private static void validateKey(String type, String sport, long itemId) {
		if (!TYPES.contains(type) || !SPORTS.contains(sport) || itemId <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID);
		}
	}

	private static Query key(String userId, String type, String sport, long itemId) {
		return Query.query(Criteria.where("userId").is(userId).and("type").is(type).and("sport").is(sport)
				.and("itemId").is(itemId));
	}

	private void ensureIndex() {
		if (indexReady) {
			return;
		}
		try {
			mongo.indexOps(Favorite.class).createIndex(new Index().on("userId", Sort.Direction.ASC)
					.on("type", Sort.Direction.ASC).on("sport", Sort.Direction.ASC)
					.on("itemId", Sort.Direction.ASC).unique());
			indexReady = true;
		} catch (RuntimeException e) {
			log.warn("Favorites index could not be created yet ({})", e.getClass().getSimpleName());
		}
	}
}
