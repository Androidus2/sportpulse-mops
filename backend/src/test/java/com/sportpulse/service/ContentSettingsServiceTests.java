package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.model.PopularCompetition;
import com.sportpulse.model.SportSetting;

class ContentSettingsServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private final MongoTemplate mongo = mock(MongoTemplate.class);
	private final ContentSettingsService service = new ContentSettingsService(mongo, Clock.fixed(NOW, ZoneOffset.UTC));

	private void stored(List<SportSetting> sports, List<PopularCompetition> popular) {
		when(mongo.findAll(SportSetting.class)).thenReturn(sports);
		when(mongo.find(any(Query.class), eq(PopularCompetition.class))).thenReturn(popular);
	}

	@Test
	void everySportIsOnUntilAnAdminTurnsItOff() {
		stored(List.of(new SportSetting("hockey", false, NOW)), List.of());
		assertTrue(service.isEnabled("football"));
		assertTrue(service.isEnabled("basketball"));
		assertFalse(service.isEnabled("hockey"));
		var error = assertThrows(ResponseStatusException.class, () -> service.requireEnabled("hockey"));
		assertEquals(404, error.getStatusCode().value());
		assertDoesNotThrow(() -> service.requireEnabled("football"));
	}

	@Test
	void popularCompetitionsKeepTheOrderTheyWereMarkedIn() {
		stored(List.of(), List.of(new PopularCompetition("football:39", "football", 39, "Premier League", NOW),
				new PopularCompetition("football:283", "football", 283, "Liga I", NOW.plusSeconds(1))));
		var popular = service.settings().popularCompetitions();
		assertEquals(List.of(39L, 283L), popular.stream().map(item -> item.id()).toList());
		var query = ArgumentCaptor.forClass(Query.class);
		verify(mongo).find(query.capture(), eq(PopularCompetition.class));
		assertEquals(1, query.getValue().getSortObject().getInteger("createdAt"));
	}

	@Test
	void settingsAreCachedAndAChangeAppliesImmediately() {
		stored(List.of(), List.of());
		service.settings();
		service.settings();
		verify(mongo, times(1)).findAll(SportSetting.class);

		when(mongo.findAll(SportSetting.class)).thenReturn(List.of(new SportSetting("basketball", false, NOW)));
		var after = service.setSportEnabled("basketball", false);
		assertFalse(after.sports().stream().filter(s -> s.id().equals("basketball")).findFirst().orElseThrow().enabled());
		assertFalse(service.isEnabled("basketball"));
		var update = ArgumentCaptor.forClass(Update.class);
		verify(mongo).upsert(any(Query.class), update.capture(), eq(SportSetting.class));
		assertEquals(false, update.getValue().getUpdateObject().get("$set", org.bson.Document.class).get("enabled"));
	}

	@Test
	void theLastActiveSportCannotBeTurnedOff() {
		stored(List.of(new SportSetting("basketball", false, NOW), new SportSetting("hockey", false, NOW)), List.of());
		var error = assertThrows(ResponseStatusException.class, () -> service.setSportEnabled("football", false));
		assertEquals(409, error.getStatusCode().value());
		verify(mongo, never()).upsert(any(Query.class), any(Update.class), eq(SportSetting.class));
	}

	@Test
	void invalidChangesAreRejected() {
		stored(List.of(), List.of());
		assertThrows(ResponseStatusException.class, () -> service.setSportEnabled("tennis", false));
		assertThrows(ResponseStatusException.class, () -> service.setSportEnabled("football", null));
		assertThrows(ResponseStatusException.class, () -> service.addPopular("football", 0, "X"));
		assertThrows(ResponseStatusException.class, () -> service.addPopular("football", 1, " "));
	}

	@Test
	void ifTheDatabaseIsDownEverySportStaysOn() {
		when(mongo.findAll(SportSetting.class)).thenThrow(new IllegalStateException());
		assertTrue(service.isEnabled("hockey"));
		assertTrue(service.settings().popularCompetitions().isEmpty());
	}
}
