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
import com.sportpulse.dto.players.PlayerResponse.PlayerStats;
import com.sportpulse.repository.CachedProviderResponseRepository;

class PlayerServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private final ObjectMapper mapper = new ObjectMapper();
	private final ApiSportsClient client = mock(ApiSportsClient.class);
	private final CachedProviderResponseRepository repository = mock(CachedProviderResponseRepository.class);
	private final PlayerService service = new PlayerService(
			new ProviderCache(client, repository, Clock.fixed(NOW, ZoneOffset.UTC)));

	PlayerServiceTests() {
		when(repository.findById(any())).thenReturn(Optional.empty());
	}

	private void respond(String path, Map<String, ?> params, String json) throws Exception {
		when(client.get(eq("football"), eq(path), eq(params))).thenReturn(mapper.readTree(json));
	}

	private void profileAndSeasons() throws Exception {
		respond("/players/profiles", Map.of("player", 7L), """
				{"response":[{"player":{"id":7,"name":"D. Bîrligea","firstname":"Daniel","lastname":"Bîrligea","age":25,
				 "birth":{"date":"2000-04-19","place":"Cluj-Napoca","country":"Romania"},"nationality":"Romania",
				 "height":"185 cm","weight":"79 kg","position":"Attacker","photo":"https://x/7.png"}}]}
				""");
		respond("/players/seasons", Map.of("player", 7L), "{\"response\":[2022,2024,2023,2027]}");
	}

	private static String season(int season, String lines) {
		return "{\"response\":[{\"player\":{\"id\":7,\"name\":\"D. Bîrligea\"},\"statistics\":[" + lines + "]}]}";
	}

	private static String line(String league, Integer appearances, Integer minutes, Integer goals, Integer assists,
			Integer yellow, Integer yellowRed, Integer red) {
		return """
				{"team":{"id":559,"name":"FCSB","logo":null},"league":{"name":"%s","country":"Romania","logo":null},
				 "games":{"appearences":%s,"lineups":%s,"minutes":%s,"position":"Attacker"},
				 "goals":{"total":%s,"assists":%s},"cards":{"yellow":%s,"yellowred":%s,"red":%s}}
				""".formatted(league, appearances, appearances, minutes, goals, assists, yellow, yellowRed, red);
	}

	@Test
	void showsTheProfileAndTheLatestStartedSeasonByDefault() throws Exception {
		profileAndSeasons();
		respond("/players", Map.of("id", 7L, "season", 2024), season(2024, String.join(",",
				line("Liga I", 30, 2500, 15, 5, 4, 0, 1),
				line("Cupa României", 3, 200, 2, 1, 0, 1, null),
				line("Supercupa", 0, null, null, null, null, null, null))));

		var player = service.getPlayer("football", 7, null);
		assertEquals("D. Bîrligea", player.name());
		assertEquals(25, player.age());
		assertEquals("Romania", player.nationality());
		assertEquals("185 cm", player.height());
		assertEquals("Atacant", player.position());
		assertEquals("https://x/7.png", player.photo());
		assertEquals("Cluj-Napoca, Romania", player.birthPlace());
		assertEquals(List.of(2027, 2024, 2023, 2022), player.seasons());
		assertEquals(2024, player.season());
		assertNull(player.statsMessage());
		assertEquals(2, player.competitions().size(), "a competition with no appearances is left out");
		assertEquals(new PlayerStats(33, 33, 2700, 17, 6, 4, 2), player.totals());
	}

	@Test
	void aSelectedSeasonAsksForThatSeasonsStatistics() throws Exception {
		profileAndSeasons();
		respond("/players", Map.of("id", 7L, "season", 2022), season(2022, line("Liga I", 10, 700, 3, 0, 1, 0, 0)));
		var player = service.getPlayer("football", 7, 2022);
		assertEquals(2022, player.season());
		assertEquals(3, player.totals().goals());
		verify(repository).save(argThat(entry -> entry.id().equals("football:/players?id=7&season=2022")
				&& entry.expiresAt().equals(NOW.plus(PlayerService.PAST_SEASON_TTL))));
	}

	@Test
	void aSeasonThePlayerNeverPlayedIsRejected() throws Exception {
		profileAndSeasons();
		var error = assertThrows(ResponseStatusException.class, () -> service.getPlayer("football", 7, 2010));
		assertEquals(400, error.getStatusCode().value());
	}

	@Test
	void unavailableStatisticsLeaveTheProfileWithAnExplicitMessage() throws Exception {
		profileAndSeasons();
		when(client.get(eq("football"), eq("/players"), any())).thenThrow(
				new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Planul API-Sports nu permite accesul la data selectată."));
		var player = service.getPlayer("football", 7, null);
		assertEquals("D. Bîrligea", player.name());
		assertNull(player.totals());
		assertEquals("Planul API-Sports nu permite accesul la statisticile din sezonul 2024/2025.", player.statsMessage());
	}

	private static final ResponseStatusException SEASON_REFUSED = new ResponseStatusException(HttpStatus.BAD_GATEWAY,
			"Planul API-Sports nu permite accesul la acest sezon. Sezoane disponibile: 2022–2023.");

	@Test
	void byDefaultFallsBackToTheNewestSeasonThePlanAllows() throws Exception {
		profileAndSeasons();
		when(client.get(eq("football"), eq("/players"), eq(Map.of("id", 7L, "season", 2024)))).thenThrow(SEASON_REFUSED);
		respond("/players", Map.of("id", 7L, "season", 2023), season(2023, line("Liga I", 12, 900, 4, 2, 1, 0, 0)));
		var player = service.getPlayer("football", 7, null);
		assertEquals(2023, player.season());
		assertEquals(4, player.totals().goals());
		assertNull(player.statsMessage());
	}

	@Test
	void anExplicitlyChosenRefusedSeasonNamesTheAllowedRange() throws Exception {
		profileAndSeasons();
		when(client.get(eq("football"), eq("/players"), eq(Map.of("id", 7L, "season", 2024)))).thenThrow(SEASON_REFUSED);
		var player = service.getPlayer("football", 7, 2024);
		assertEquals(2024, player.season());
		assertEquals("Planul API-Sports nu permite accesul la statisticile din sezonul 2024/2025."
				+ " Sezoane disponibile în plan: 2022/2023 – 2023/2024.", player.statsMessage());
	}

	@Test
	void aSeasonWithoutStatisticsSaysSo() throws Exception {
		profileAndSeasons();
		respond("/players", Map.of("id", 7L, "season", 2024), "{\"response\":[]}");
		var player = service.getPlayer("football", 7, null);
		assertEquals("Nu există statistici pentru sezonul 2024/2025.", player.statsMessage());
		assertTrue(player.competitions().isEmpty());
	}

	@Test
	void anUnknownPlayerIsNotFound() throws Exception {
		respond("/players/profiles", Map.of("player", 7L), "{\"response\":[]}");
		respond("/players/seasons", Map.of("player", 7L), "{\"response\":[]}");
		respond("/players", Map.of("id", 7L, "season", 2026), "{\"response\":[]}");
		var error = assertThrows(ResponseStatusException.class, () -> service.getPlayer("football", 7, null));
		assertEquals(404, error.getStatusCode().value());
	}

	@Test
	void currentSeasonStartsInJuly() {
		assertEquals(2026, PlayerService.currentSeason(Instant.parse("2026-07-01T00:00:00Z")));
		assertEquals(2025, PlayerService.currentSeason(Instant.parse("2026-06-30T00:00:00Z")));
	}
}
