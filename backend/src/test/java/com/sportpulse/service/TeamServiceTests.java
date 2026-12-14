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
import com.sportpulse.dto.teams.TeamResponse;
import com.sportpulse.model.CachedTeam;
import com.sportpulse.repository.CachedTeamRepository;

class TeamServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private static final long DAY = 86_400;
	private final ObjectMapper mapper = new ObjectMapper();
	private final ApiSportsClient client = mock(ApiSportsClient.class);
	private final CachedTeamRepository repository = mock(CachedTeamRepository.class);
	private final TeamService service = new TeamService(client, repository, Clock.fixed(NOW, ZoneOffset.UTC));

	private void respond(String sport, String path, Map<String, ?> params, String json) throws Exception {
		when(client.get(eq(sport), eq(path), eq(params))).thenReturn(mapper.readTree(json));
	}

	private static String fixture(long id, long timestamp, String status, long homeId, long awayId, Integer home,
			Integer away) {
		return """
				{"fixture":{"id":%d,"timestamp":%d,"status":{"short":"%s"}},"league":{"name":"Liga I"},
				 "teams":{"home":{"id":%d,"name":"T%d","logo":"https://x/%d.png"},"away":{"id":%d,"name":"T%d","logo":null}},
				 "goals":{"home":%s,"away":%s}}
				""".formatted(id, timestamp, status, homeId, homeId, homeId, awayId, awayId, home, away);
	}

	private void footballTeam() throws Exception {
		respond("football", "/teams", Map.of("id", 559L), """
				{"response":[{"team":{"id":559,"name":"FCSB","country":"Romania","founded":1947,"logo":"https://x/559.png"},
				 "venue":{"name":"Arena Națională","city":"București"}}]}
				""");
	}

	@Test
	void footballShowsInfoAndTheLastResultsFromTheTeamsSide() throws Exception {
		footballTeam();
		long t = NOW.getEpochSecond();
		respond("football", "/fixtures", Map.of("team", 559L, "last", 5), "{\"response\":[" + String.join(",",
				fixture(1, t - 5 * DAY, "FT", 559, 10, 2, 0),
				fixture(2, t - 4 * DAY, "FT", 11, 559, 1, 1),
				fixture(3, t - 3 * DAY, "AET", 12, 559, 3, 1),
				fixture(4, t - 2 * DAY, "PEN", 559, 13, 1, 1),
				fixture(5, t - DAY, "FT", 14, 559, 0, 2)) + "]}");
		respond("football", "/fixtures", Map.of("team", 559L, "next", 5), "{\"response\":[" + String.join(",",
				fixture(7, t + 2 * DAY, "NS", 15, 559, null, null),
				fixture(6, t + DAY, "NS", 559, 16, null, null)) + "]}");

		var team = service.getTeam("football", 559);
		assertEquals("FCSB", team.name());
		assertEquals("Romania", team.country());
		assertEquals(1947, team.founded());
		assertEquals("Arena Națională", team.venue());
		assertEquals(List.of(5L, 4L, 3L, 2L, 1L), team.lastResults().stream().map(TeamResponse.TeamMatch::id).toList());
		assertEquals(List.of("W", "D", "L", "D", "W"),
				team.lastResults().stream().map(TeamResponse.TeamMatch::outcome).toList());
		var away = team.lastResults().get(0);
		assertFalse(away.home());
		assertEquals("T14", away.opponent());
		assertEquals(14L, away.opponentId());
		assertEquals(2, away.goalsFor());
		assertEquals(0, away.goalsAgainst());
		assertEquals(List.of(6L, 7L), team.nextMatches().stream().map(TeamResponse.TeamMatch::id).toList());
		assertNull(team.resultsError());
		verify(repository).save(argThat(entry -> entry.id().equals("team:football:559")
				&& entry.expiresAt().equals(NOW.plus(TeamService.TTL))));
	}

	@Test
	void aSectionThePlanRefusesGetsItsOwnMessageAndTheRestStillShows() throws Exception {
		footballTeam();
		when(client.get(eq("football"), eq("/fixtures"), eq(Map.of("team", 559L, "last", 5)))).thenThrow(
				new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Planul API-Sports nu permite accesul la data selectată."));
		respond("football", "/fixtures", Map.of("team", 559L, "next", 5), "{\"response\":[]}");

		var team = service.getTeam("football", 559);
		assertEquals("FCSB", team.name());
		assertEquals(TeamService.PLAN_RESULTS, team.resultsError());
		assertNull(team.fixturesError());
		assertTrue(team.nextMatches().isEmpty());
		verify(repository).save(argThat(entry -> entry.expiresAt().equals(NOW.plus(TeamService.PARTIAL_TTL))));
	}

	@Test
	void basketballAndHockeyUseTheCurrentSeasonsGames() throws Exception {
		long t = NOW.getEpochSecond();
		respond("hockey", "/teams", Map.of("id", 7L),
				"{\"response\":[{\"id\":7,\"name\":\"Steaua\",\"logo\":null,\"country\":{\"name\":\"Romania\"}}]}");
		respond("hockey", "/games", Map.of("team", 7L, "season", "2026"), """
				{"response":[
				 {"id":1,"timestamp":%d,"status":{"short":"FT"},"league":{"name":"Liga"},
				  "teams":{"home":{"id":7,"name":"Steaua"},"away":{"id":8,"name":"Corona"}},"scores":{"home":2,"away":5}},
				 {"id":2,"timestamp":%d,"status":{"short":"AP"},"league":{"name":"Liga"},
				  "teams":{"home":{"id":9,"name":"Gheorgheni"},"away":{"id":7,"name":"Steaua"}},"scores":{"home":3,"away":4}},
				 {"id":3,"timestamp":%d,"status":{"short":"NS"},"league":{"name":"Liga"},
				  "teams":{"home":{"id":7,"name":"Steaua"},"away":{"id":8,"name":"Corona"}},"scores":{"home":null,"away":null}}
				]}
				""".formatted(t - 2 * DAY, t - DAY, t + DAY));

		var team = service.getTeam("hockey", 7);
		assertEquals("Romania", team.country());
		assertEquals(List.of("W", "L"), team.lastResults().stream().map(TeamResponse.TeamMatch::outcome).toList());
		assertEquals(List.of(3L), team.nextMatches().stream().map(TeamResponse.TeamMatch::id).toList());
	}

	@Test
	void seasonsFollowEachSportsFormat() {
		assertEquals("2026-2027", TeamService.season("basketball", Instant.parse("2026-12-14T00:00:00Z")));
		assertEquals("2025-2026", TeamService.season("basketball", Instant.parse("2026-03-01T00:00:00Z")));
		assertEquals("2026", TeamService.season("hockey", Instant.parse("2026-09-01T00:00:00Z")));
	}

	@Test
	void anUnknownTeamIsA404AndIsNotCached() throws Exception {
		respond("football", "/teams", Map.of("id", 1L), "{\"response\":[]}");
		var error = assertThrows(ResponseStatusException.class, () -> service.getTeam("football", 1));
		assertEquals(404, error.getStatusCode().value());
		verify(repository, never()).save(any());
	}

	@Test
	void aFreshCacheIsUsedWithoutCallingTheProvider() throws Exception {
		var saved = new TeamResponse("football", 559, "FCSB", null, null, null, null, null, List.of(), List.of(),
				null, null, NOW, false);
		when(repository.findById("team:football:559"))
				.thenReturn(Optional.of(new CachedTeam("team:football:559", saved, NOW.plusSeconds(60))));
		assertSame(saved, service.getTeam("football", 559));
		verifyNoInteractions(client);
	}

	@Test
	void whenTheProviderFailsTheLastSavedCopyIsShownAsStale() throws Exception {
		var saved = new TeamResponse("football", 559, "FCSB", null, null, null, null, null, List.of(), List.of(),
				null, null, NOW.minusSeconds(7200), false);
		when(repository.findById("team:football:559"))
				.thenReturn(Optional.of(new CachedTeam("team:football:559", saved, NOW.minusSeconds(1))));
		when(client.get(anyString(), anyString(), anyMap()))
				.thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Limita de cereri API-Sports a fost atinsă."));
		var team = service.getTeam("football", 559);
		assertTrue(team.stale());
		assertEquals("FCSB", team.name());
		verify(repository, never()).save(any());
	}
}
