package com.sportpulse.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sportpulse.service.ContentSettingsService;
import com.sportpulse.service.PlayerService;

@WebMvcTest(PlayerController.class)
class PlayerControllerTests {

	@MockitoBean private ContentSettingsService contentSettings;
	@MockitoBean private PlayerService service;
	@Autowired private MockMvc mvc;

	@Test
	void passesTheSelectedSeason() throws Exception {
		mvc.perform(get("/api/players/football/7?season=2023")).andExpect(status().isOk());
		verify(service).getPlayer("football", 7, 2023);
		mvc.perform(get("/api/players/football/7")).andExpect(status().isOk());
		verify(service).getPlayer("football", 7, null);
	}

	@Test
	void invalidRequestsDoNotReachTheProvider() throws Exception {
		mvc.perform(get("/api/players/football/0")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/players/football/7?season=12")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/players/hockey/7")).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Profilurile jucătorilor sunt disponibile momentan doar pentru fotbal."));
		verifyNoInteractions(service);
	}
}
