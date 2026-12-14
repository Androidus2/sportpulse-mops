package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.standings.StandingsResponse;
import com.sportpulse.model.CachedStandings;
import com.sportpulse.repository.CachedStandingsRepository;

class StandingsServiceTests {

	private static final String KEY = "standings:football:283:2023";
	private final ApiSportsClient client = mock(ApiSportsClient.class);
	private final CachedStandingsRepository repository = mock(CachedStandingsRepository.class);
	private final StandingsService service = new StandingsService(client, repository);
	private final ObjectMapper mapper = new ObjectMapper();
	private final StandingsResponse saved = new StandingsResponse(List.of(), Instant.parse("2026-11-08T12:00:00Z"), false);

	@Test
	void freshCacheDoesNotCallOrCountAnApiRequest() {
		when(repository.findById(KEY)).thenReturn(Optional.of(new CachedStandings(KEY, saved, Instant.now().plusSeconds(60))));
		assertSame(saved, service.getStandings("football", "283", "2023"));
		verifyNoInteractions(client);
	}

	@Test
	void quotaFailureReturnsLastGoodDataWithItsOriginalTimestamp() throws Exception {
		when(repository.findById(KEY)).thenReturn(Optional.of(new CachedStandings(KEY, saved, Instant.now().minusSeconds(1))));
		when(client.get(anyString(), anyString(), anyMap())).thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "quota"));
		var response = service.getStandings("football", "283", "2023");
		assertTrue(response.stale());
		assertEquals(saved.updatedAt(), response.updatedAt());
		verify(repository, never()).save(any());
	}

	@Test
	void noCachedDataProducesAnErrorInsteadOfCachingAnEmptyTable() throws Exception {
		when(client.get(anyString(), anyString(), anyMap())).thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "quota"));
		assertEquals(502, assertThrows(ResponseStatusException.class, () -> service.getStandings("football", "283", "2023")).getStatusCode().value());
		verify(repository, never()).save(any());
	}

	@Test
	void mapsValidDataAndCachesItForSixHours() throws Exception {
		when(client.get("football", "/standings", Map.of("league", "283", "season", "2023"))).thenReturn(mapper.readTree("""
			{"response":[{"league":{"id":283,"name":"Liga I","country":"Romania","season":2023,"standings":[[
			{"rank":1,"team":{"id":559,"name":"FCSB"},"points":64,"goalsDiff":25,"group":"Regular Season","form":"WWDWL",
			 "all":{"played":30,"win":19,"draw":7,"lose":4,"goals":{"for":53,"against":28}}}
			]]}}]}
			"""));
		var response = service.getStandings("football", "283", "2023");
		var row = response.standings().getFirst().rows().getFirst();
		assertEquals("FCSB", row.team());
		assertEquals(64, row.points());
		assertEquals(53, row.goalsFor());
		assertEquals(559, row.teamId());
		assertEquals(283, response.standings().getFirst().leagueId());
		assertEquals(2023, response.standings().getFirst().season());
		assertFalse(response.stale());
		verify(repository).save(argThat(entry -> entry.id().equals(KEY) && entry.data().equals(response)
				&& entry.expiresAt().isAfter(Instant.now().plusSeconds(21590))
				&& entry.expiresAt().isBefore(Instant.now().plusSeconds(21610))));
	}

	@Test
	void aValidEmptyProviderResponseCanBeCached() throws Exception {
		when(client.get(anyString(), anyString(), anyMap())).thenReturn(mapper.readTree("{\"response\":[]}"));
		assertTrue(service.getStandings("football", "283", "2023").standings().isEmpty());
		verify(repository).save(any());
	}

	@Test
	void incompleteProviderDataDoesNotReplaceTheCache() throws Exception {
		when(repository.findById(KEY)).thenReturn(Optional.of(new CachedStandings(KEY, saved, Instant.now().minusSeconds(1))));
		when(client.get(anyString(), anyString(), anyMap())).thenReturn(mapper.readTree("{\"response\":[{\"league\":null}]}"));
		assertTrue(service.getStandings("football", "283", "2023").stale());
		verify(repository, never()).save(any());
	}

	@Test
	void cacheOutagesDoNotHideValidProviderData() throws Exception {
		when(repository.findById(anyString())).thenThrow(new IllegalStateException());
		when(repository.save(any())).thenThrow(new IllegalStateException());
		when(client.get(anyString(), anyString(), anyMap())).thenReturn(mapper.readTree("{\"response\":[]}"));
		assertFalse(service.getStandings("football", "283", "2023").stale());
	}

	@ParameterizedTest
	@ValueSource(strings = { "basketball", "hockey" })
	void mapsOtherSportsGroupsWithoutInventingMissingStatistics(String sport) throws Exception {
		when(client.get(sport, "/standings", Map.of("league", "116", "season", "2023"))).thenReturn(mapper.readTree("""
				{"response":[[
				  {"position":2,"team":{"id":1,"name":"Alpha"},"league":{"id":116,"name":"League"},
				   "group":{"name":"East"},"games":{"played":9,"win":{"total":6},"lose":3},
				   "points":%s,"goals":{"for":22,"against":18},"description":"Promotion"},
				  {"position":1,"team":{"id":2,"name":"Bravo"},"league":{"id":116,"name":"League"},"group":{"name":"East"}},
				  {"position":1,"team":{"id":3,"name":"Charlie"},"league":{"id":116,"name":"League"},"group":{"name":"West"}}
				]]}
				""".formatted(sport.equals("basketball") ? "{\"for\":750,\"against\":700}" : "15")));
		var tables = service.getStandings(sport, "116", "2023").standings();
		assertEquals(List.of("East", "West"), tables.stream().map(StandingsResponse.StandingsTable::group).toList());
		var row = tables.getFirst().rows().get(1);
		assertEquals("Alpha", row.team());
		assertEquals(6, row.won());
		assertEquals(3, row.lost());
		assertNull(row.drawn());
		assertEquals(sport.equals("basketball") ? 50 : 4, row.goalDiff());
		assertEquals(sport.equals("basketball") ? null : 15, row.points());
		assertEquals("champions", row.zone());
	}
}
