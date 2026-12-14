package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.model.CachedProviderResponse;
import com.sportpulse.repository.CachedProviderResponseRepository;

class ProviderCacheTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private final ApiSportsClient client = mock(ApiSportsClient.class);
	private final CachedProviderResponseRepository repository = mock(CachedProviderResponseRepository.class);
	private final ProviderCache cache = new ProviderCache(client, repository, Clock.fixed(NOW, ZoneOffset.UTC));
	private final String key = ProviderCache.key("football", "/players", Map.of("season", 2024, "id", 1));

	@Test
	void keysDoNotDependOnParameterOrder() {
		assertEquals("football:/players?id=1&season=2024", key);
	}

	@Test
	void aFreshCopyIsServedWithoutCallingTheProvider() throws Exception {
		when(repository.findById(key)).thenReturn(Optional.of(new CachedProviderResponse(key,
				"{\"response\":[1]}", NOW.minusSeconds(60), NOW.plusSeconds(60))));
		var result = cache.get("football", "/players", Map.of("id", 1, "season", 2024), body -> Duration.ZERO);
		assertEquals(1, result.body().path("response").get(0).asInt());
		assertFalse(result.stale());
		verifyNoInteractions(client);
	}

	@Test
	void aNewResponseIsSavedWithTheTtlChosenFromTheBody() throws Exception {
		when(repository.findById(key)).thenReturn(Optional.empty());
		when(client.get(eq("football"), eq("/players"), any())).thenReturn(new ObjectMapper().readTree("{\"response\":[]}"));
		cache.get("football", "/players", Map.of("id", 1, "season", 2024),
				body -> body.path("response").isEmpty() ? Duration.ofMinutes(5) : Duration.ofHours(1));
		verify(repository).save(argThat(entry -> entry.expiresAt().equals(NOW.plus(Duration.ofMinutes(5)))));
	}

	@Test
	void anExpiredCopyIsServedAsStaleWhenTheProviderFails() throws Exception {
		Instant fetched = NOW.minusSeconds(7200);
		when(repository.findById(key)).thenReturn(Optional.of(new CachedProviderResponse(key, "{\"response\":[]}",
				fetched, NOW.minusSeconds(60))));
		when(client.get(any(), any(), any())).thenThrow(new IllegalStateException("down"));
		var result = cache.get("football", "/players", Map.of("id", 1, "season", 2024), body -> Duration.ZERO);
		assertTrue(result.stale());
		assertEquals(fetched, result.fetchedAt());
		verify(repository, never()).save(any());
	}

	@Test
	void withoutACopyTheProviderErrorIsRethrown() throws Exception {
		when(repository.findById(key)).thenReturn(Optional.empty());
		when(client.get(any(), any(), any())).thenThrow(new IllegalStateException("down"));
		assertThrows(IllegalStateException.class,
				() -> cache.get("football", "/players", Map.of("id", 1, "season", 2024), body -> Duration.ZERO));
	}
}
