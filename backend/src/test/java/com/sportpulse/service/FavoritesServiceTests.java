package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.model.Favorite;

class FavoritesServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private final MongoTemplate mongo = mock(MongoTemplate.class);
	private final FavoritesService service = new FavoritesService(mongo, Clock.fixed(NOW, ZoneOffset.UTC));

	FavoritesServiceTests() {
		when(mongo.indexOps(Favorite.class)).thenReturn(mock(IndexOperations.class));
	}

	@Test
	void addingIsAnUpsertOnTheUserAndItemSoRepeatsDoNotDuplicate() {
		service.add("u1", "team", "football", 559, " FCSB ", "https://media.api-sports.io/football/teams/559.png");
		var query = ArgumentCaptor.forClass(Query.class);
		var update = ArgumentCaptor.forClass(Update.class);
		var options = ArgumentCaptor.forClass(FindAndModifyOptions.class);
		verify(mongo).findAndModify(query.capture(), update.capture(), options.capture(), eq(Favorite.class));
		var key = query.getValue().getQueryObject();
		assertEquals("u1", key.getString("userId"));
		assertEquals("team", key.getString("type"));
		assertEquals("football", key.getString("sport"));
		assertEquals(559L, key.get("itemId"));
		var changes = update.getValue().getUpdateObject();
		assertEquals("FCSB", changes.get("$set", org.bson.Document.class).getString("name"));
		assertEquals(NOW, changes.get("$setOnInsert", org.bson.Document.class).get("createdAt"));
		assertTrue(options.getValue().isUpsert());
	}

	@ParameterizedTest
	@CsvSource({ "player,football,1,Name,", "team,tennis,1,Name,", "team,football,0,Name,", "team,football,1,' ',",
			"team,football,1,Name,http://insecure.example/logo.png", "team,football,1,Name,javascript:alert(1)" })
	void invalidFavoritesAreRejectedBeforeTheDatabase(String type, String sport, long id, String name, String logo) {
		assertThrows(ResponseStatusException.class, () -> service.add("u1", type, sport, id, name, logo));
		verify(mongo, never()).findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class),
				eq(Favorite.class));
	}

	@Test
	void aNewFavoriteIsRefusedAboveTheLimit() {
		when(mongo.exists(any(Query.class), eq(Favorite.class))).thenReturn(false);
		when(mongo.count(any(Query.class), eq(Favorite.class))).thenReturn((long) FavoritesService.MAX_FAVORITES);
		var error = assertThrows(ResponseStatusException.class,
				() -> service.add("u1", "team", "football", 1, "Name", null));
		assertEquals(409, error.getStatusCode().value());
	}

	@Test
	void removingOnlyTouchesTheUsersOwnItem() {
		service.remove("u1", "competition", "football", 283);
		var query = ArgumentCaptor.forClass(Query.class);
		verify(mongo).remove(query.capture(), eq(Favorite.class));
		assertEquals("u1", query.getValue().getQueryObject().getString("userId"));
		assertEquals(283L, query.getValue().getQueryObject().get("itemId"));
	}

	@Test
	void listingIsScopedToTheUser() {
		service.list("u1");
		var query = ArgumentCaptor.forClass(Query.class);
		verify(mongo).find(query.capture(), eq(Favorite.class));
		assertEquals("u1", query.getValue().getQueryObject().getString("userId"));
	}
}
