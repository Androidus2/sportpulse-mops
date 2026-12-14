package com.sportpulse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sportpulse.model.Favorite;
import com.sportpulse.model.UserAccount;
import com.sportpulse.service.AuthService;
import com.sportpulse.service.FavoritesService;

import jakarta.servlet.http.Cookie;

@WebMvcTest(FavoritesController.class)
class FavoritesControllerTests {

	private static final Cookie SESSION = new Cookie("sportpulse_session", "token-1");
	private static final Favorite FCSB = new Favorite("f1", "u1", "team", "football", 559, "FCSB", null, Instant.EPOCH);

	@Autowired private MockMvc mvc;
	@MockitoBean private AuthService auth;
	@MockitoBean private FavoritesService favorites;

	private void loggedIn() {
		when(auth.currentUser("token-1"))
				.thenReturn(Optional.of(new UserAccount("u1", "ana@example.com", "$2a$", Instant.EPOCH, 0, null, null)));
	}

	@Test
	void visitorsCannotReadOrChangeFavorites() throws Exception {
		mvc.perform(get("/api/favorites")).andExpect(status().isUnauthorized());
		mvc.perform(put("/api/favorites/team/football/559").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"FCSB\"}")).andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value("Autentificați-vă pentru a salva favorite."));
		mvc.perform(delete("/api/favorites/team/football/559")).andExpect(status().isUnauthorized());
		verifyNoInteractions(favorites);
	}

	@Test
	void listsTheUsersFavoritesWithoutInternalFields() throws Exception {
		loggedIn();
		when(favorites.list("u1")).thenReturn(List.of(FCSB));
		mvc.perform(get("/api/favorites").cookie(SESSION)).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].type").value("team")).andExpect(jsonPath("$[0].id").value(559))
				.andExpect(jsonPath("$[0].name").value("FCSB")).andExpect(jsonPath("$[0].userId").doesNotExist());
	}

	@Test
	void addsAndRemovesForTheLoggedInUser() throws Exception {
		loggedIn();
		when(favorites.add(any(), any(), any(), any(Long.class), any(), any())).thenReturn(FCSB);
		mvc.perform(put("/api/favorites/team/football/559").cookie(SESSION).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"FCSB\",\"logo\":null}")).andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("FCSB"));
		verify(favorites).add("u1", "team", "football", 559, "FCSB", null);
		mvc.perform(delete("/api/favorites/team/football/559").cookie(SESSION)).andExpect(status().isNoContent());
		verify(favorites).remove("u1", "team", "football", 559);
	}
}
