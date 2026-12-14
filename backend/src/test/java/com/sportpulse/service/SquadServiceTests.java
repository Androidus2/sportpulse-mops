package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.players.SquadResponse.SquadGroup;
import com.sportpulse.dto.players.SquadResponse.SquadPlayer;
import com.sportpulse.repository.CachedProviderResponseRepository;

class SquadServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private final ApiSportsClient client = mock(ApiSportsClient.class);
	private final CachedProviderResponseRepository repository = mock(CachedProviderResponseRepository.class);
	private final SquadService service = new SquadService(
			new ProviderCache(client, repository, Clock.fixed(NOW, ZoneOffset.UTC)));

	SquadServiceTests() {
		when(repository.findById(any())).thenReturn(Optional.empty());
	}

	@Test
	void footballPlayersAreGroupedByPositionInTheUsualOrderAndSortedByNumber() throws Exception {
		when(client.get("football", "/players/squads", Map.of("team", 559L))).thenReturn(new ObjectMapper().readTree("""
				{"response":[{"team":{"id":559},"players":[
				 {"id":5,"name":"Striker","age":24,"number":9,"position":"Attacker","photo":"https://x/5.png"},
				 {"id":2,"name":"Back","age":30,"number":4,"position":"Defender","photo":null},
				 {"id":3,"name":"Keeper Two","age":22,"number":12,"position":"Goalkeeper"},
				 {"id":1,"name":"Keeper","age":33,"number":1,"position":"Goalkeeper"},
				 {"id":4,"name":"Mid","age":27,"number":null,"position":"Midfielder"},
				 {"id":6,"name":"Mystery","age":19,"number":40,"position":"Coach"},
				 {"id":null,"name":"Broken"}
				]}]}
				"""));
		var squad = service.getSquad("football", 559);
		assertNull(squad.message());
		assertEquals(List.of("Portari", "Fundași", "Mijlocași", "Atacanți", "Alții"),
				squad.groups().stream().map(SquadGroup::label).toList());
		assertEquals(List.of(1L, 3L), squad.groups().get(0).players().stream().map(SquadPlayer::id).toList());
		var striker = squad.groups().get(3).players().get(0);
		assertEquals("Striker", striker.name());
		assertEquals(9, striker.number());
		assertEquals(24, striker.age());
		assertEquals("https://x/5.png", striker.photo());
		assertEquals("Atacant", striker.position());
		verify(repository).save(argThat(entry -> entry.expiresAt().equals(NOW.plus(SquadService.TTL))));
	}

	@Test
	void anEmptySquadIsAMessageNotAnError() throws Exception {
		when(client.get(any(), any(), any())).thenReturn(new ObjectMapper().readTree("{\"response\":[]}"));
		var squad = service.getSquad("football", 559);
		assertTrue(squad.groups().isEmpty());
		assertEquals(SquadService.EMPTY, squad.message());
	}

	@Test
	void otherSportsGetAMessageWithoutAProviderCall() {
		var squad = service.getSquad("hockey", 7);
		assertEquals(SquadService.ONLY_FOOTBALL, squad.message());
		verifyNoInteractions(client);
	}

	@Test
	void aPlanRefusalBecomesTheSquadPlanMessage() throws Exception {
		when(client.get(any(), any(), any())).thenThrow(
				new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Planul API-Sports nu permite accesul la data selectată."));
		var error = assertThrows(ResponseStatusException.class, () -> service.getSquad("football", 559));
		assertEquals(SquadService.PLAN, error.getReason());
	}
}
