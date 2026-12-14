package com.sportpulse.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.net.InetSocketAddress;
import java.net.Socket;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.Cookie;

/** Favorites against the MongoDB that CI starts on localhost:27017. */
@SpringBootTest
@AutoConfigureMockMvc
class FavoritesIntegrationTests {

	private static final String ACCOUNT = "{\"email\":\"ana@example.com\",\"password\":\"parola123\"}";

	@Autowired private MockMvc mvc;
	@Autowired private MongoTemplate mongo;

	@BeforeAll
	static void requireMongo() {
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress("localhost", 27017), 500);
		} catch (Exception e) {
			Assumptions.abort("MongoDB is not running on localhost:27017");
		}
	}

	@BeforeEach
	void clean() {
		mongo.dropCollection("users");
		mongo.dropCollection("revoked_tokens");
		mongo.dropCollection("favorites");
	}

	private Cookie session(String path) throws Exception {
		return mvc.perform(post("/api/auth/" + path).contentType(MediaType.APPLICATION_JSON).content(ACCOUNT))
				.andReturn().getResponse().getCookie(AuthController.SESSION_COOKIE);
	}

	@Test
	void favoritesStayInTheAccountAfterLogoutAndCanBeRemoved() throws Exception {
		Cookie first = session("register");
		for (int i = 0; i < 2; i++) {
			mvc.perform(put("/api/favorites/team/football/559").cookie(first).contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"FCSB\"}")).andExpect(status().isOk());
		}
		mvc.perform(put("/api/favorites/competition/football/283").cookie(first)
				.contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Liga I\"}")).andExpect(status().isOk());
		mvc.perform(post("/api/auth/logout").cookie(first)).andExpect(status().isNoContent());
		mvc.perform(get("/api/favorites").cookie(first)).andExpect(status().isUnauthorized());

		Cookie second = session("login");
		mvc.perform(get("/api/favorites").cookie(second)).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].type").value("competition"))
				.andExpect(jsonPath("$[1].name").value("FCSB"));

		mvc.perform(delete("/api/favorites/team/football/559").cookie(second)).andExpect(status().isNoContent());
		mvc.perform(get("/api/favorites").cookie(second)).andExpect(jsonPath("$.length()").value(1));
	}
}
