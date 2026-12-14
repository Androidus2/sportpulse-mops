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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.Cookie;

/** Admin content settings against the MongoDB that CI starts on localhost:27017. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "auth.admin-emails=boss@example.com")
class ContentSettingsIntegrationTests {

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
		for (String collection : new String[] { "users", "revoked_tokens", "sport_settings", "popular_competitions" }) {
			mongo.dropCollection(collection);
		}
	}

	private Cookie register(String email) throws Exception {
		return mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"parola123\"}"))
				.andReturn().getResponse().getCookie(AuthController.SESSION_COOKIE);
	}

	@Test
	void anAdminTurnsASportOffAndMarksCompetitionsPopularWithoutARedeploy() throws Exception {
		Cookie user = register("ana@example.com");
		Cookie admin = register("boss@example.com");
		mvc.perform(put("/api/admin/sports/hockey").cookie(user).contentType(MediaType.APPLICATION_JSON)
				.content("{\"enabled\":false}")).andExpect(status().isForbidden());

		mvc.perform(put("/api/admin/sports/hockey").cookie(admin).contentType(MediaType.APPLICATION_JSON)
				.content("{\"enabled\":false}")).andExpect(status().isOk());
		mvc.perform(get("/api/settings")).andExpect(jsonPath("$.sports[2].id").value("hockey"))
				.andExpect(jsonPath("$.sports[2].enabled").value(false));
		mvc.perform(get("/api/fixtures?sport=hockey&date=2026-12-14&timezone=UTC")).andExpect(status().isNotFound());
		mvc.perform(get("/api/teams/hockey/7")).andExpect(status().isNotFound());

		mvc.perform(put("/api/admin/popular/football/39").cookie(admin).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Premier League\"}")).andExpect(status().isOk());
		mvc.perform(put("/api/admin/popular/football/283").cookie(admin).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Liga I\"}")).andExpect(status().isOk());
		mvc.perform(get("/api/settings")).andExpect(jsonPath("$.popularCompetitions.length()").value(2))
				.andExpect(jsonPath("$.popularCompetitions[0].id").value(39));

		mvc.perform(delete("/api/admin/popular/football/39").cookie(admin)).andExpect(status().isOk());
		mvc.perform(put("/api/admin/sports/hockey").cookie(admin).contentType(MediaType.APPLICATION_JSON)
				.content("{\"enabled\":true}")).andExpect(status().isOk());
		mvc.perform(get("/api/settings")).andExpect(jsonPath("$.popularCompetitions.length()").value(1))
				.andExpect(jsonPath("$.sports[2].enabled").value(true));
	}
}
