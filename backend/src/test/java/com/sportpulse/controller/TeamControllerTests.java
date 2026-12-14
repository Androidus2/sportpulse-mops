package com.sportpulse.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sportpulse.dto.teams.TeamResponse;
import com.sportpulse.service.TeamService;

@WebMvcTest(TeamController.class)
class TeamControllerTests {

	@MockitoBean private com.sportpulse.service.ContentSettingsService contentSettings;

	@Autowired private MockMvc mvc;
	@MockitoBean private TeamService service;
	@MockitoBean private com.sportpulse.service.SquadService squads;

	@Test
	void returnsTheSquad() throws Exception {
		when(squads.getSquad("football", 559)).thenReturn(new com.sportpulse.dto.players.SquadResponse("football", 559,
				List.of(new com.sportpulse.dto.players.SquadResponse.SquadGroup("goalkeepers", "Portari", List.of())),
				null, Instant.EPOCH, false));
		mvc.perform(get("/api/teams/football/559/squad")).andExpect(status().isOk())
				.andExpect(jsonPath("$.groups[0].label").value("Portari"));
		mvc.perform(get("/api/teams/tennis/559/squad")).andExpect(status().isBadRequest());
	}

	@Test
	void returnsTheTeam() throws Exception {
		when(service.getTeam("football", 559)).thenReturn(new TeamResponse("football", 559, "FCSB", null, "Romania",
				1947, null, null, List.of(), List.of(), null, null, Instant.EPOCH, false));
		mvc.perform(get("/api/teams/football/559")).andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("FCSB")).andExpect(jsonPath("$.founded").value(1947));
	}

	@Test
	void invalidSportsAndIdsDoNotReachTheProvider() throws Exception {
		for (String path : new String[] { "/api/teams/tennis/1", "/api/teams/football/0", "/api/teams/football/-3" }) {
			mvc.perform(get(path)).andExpect(status().isBadRequest());
		}
		verifyNoInteractions(service);
	}
}
