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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.players.LineupsResponse.LineupPlayer;
import com.sportpulse.repository.CachedProviderResponseRepository;

class LineupsServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private final ApiSportsClient client = mock(ApiSportsClient.class);
	private final CachedProviderResponseRepository repository = mock(CachedProviderResponseRepository.class);
	private final LineupsService service = new LineupsService(
			new ProviderCache(client, repository, Clock.fixed(NOW, ZoneOffset.UTC)));

	LineupsServiceTests() {
		when(repository.findById(any())).thenReturn(Optional.empty());
	}

	@Test
	void mapsFormationStartersSubstitutesAndCoach() throws Exception {
		when(client.get("football", "/fixtures/lineups", Map.of("fixture", 99L))).thenReturn(new ObjectMapper().readTree("""
				{"response":[
				 {"team":{"id":559,"name":"FCSB","logo":"https://x/559.png"},"formation":"4-3-3",
				  "coach":{"id":8,"name":"Elias Charalambous","photo":"https://x/c8.png"},
				  "startXI":[
				   {"player":{"id":1,"name":"Târnovanu","number":32,"pos":"G","grid":"1:1"}},
				   {"player":{"id":2,"name":"Crețu","number":2,"pos":"D","grid":"2:4"}},
				   {"player":{"id":9,"name":"Bîrligea","number":9,"pos":"F","grid":"4:2"}}
				  ],
				  "substitutes":[{"player":{"id":20,"name":"Zima","number":34,"pos":"G","grid":null}}]},
				 {"team":{"id":10,"name":"Rapid"},"formation":"3-5-2","coach":{"id":null,"name":null},
				  "startXI":[{"player":{"id":null,"name":"Unknown","number":7,"pos":"M","grid":"bad"}}],"substitutes":[]}
				]}
				"""));
		var lineups = service.getLineups("football", 99);
		assertNull(lineups.message());
		assertEquals(2, lineups.teams().size());
		var home = lineups.teams().get(0);
		assertEquals("4-3-3", home.formation());
		assertEquals("Elias Charalambous", home.coach().name());
		assertEquals(List.of("Târnovanu", "Crețu", "Bîrligea"), home.startXI().stream().map(LineupPlayer::name).toList());
		assertEquals(new LineupPlayer(2L, "Crețu", 2, "Fundaș", "2:4"), home.startXI().get(1));
		assertEquals(new LineupPlayer(20L, "Zima", 34, "Portar", null), home.substitutes().get(0));
		var away = lineups.teams().get(1);
		assertNull(away.coach());
		assertNull(away.startXI().get(0).id());
		assertNull(away.startXI().get(0).grid());
		verify(repository).save(argThat(entry -> entry.expiresAt().equals(NOW.plus(LineupsService.TTL))));
	}

	@Test
	void unpublishedLineupsShowTheMessageAndAreAskedAgainSoon() throws Exception {
		when(client.get(any(), any(), any())).thenReturn(new ObjectMapper().readTree("{\"response\":[]}"));
		var lineups = service.getLineups("football", 99);
		assertEquals("Formațiile nu sunt disponibile încă", lineups.message());
		assertTrue(lineups.teams().isEmpty());
		verify(repository).save(argThat(entry -> entry.expiresAt().equals(NOW.plus(LineupsService.EMPTY_TTL))));
	}

	@Test
	void otherSportsDoNotCallTheProvider() {
		assertEquals(LineupsService.ONLY_FOOTBALL, service.getLineups("basketball", 5).message());
		verifyNoInteractions(client);
	}
}
