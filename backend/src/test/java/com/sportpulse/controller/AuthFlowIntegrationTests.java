package com.sportpulse.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.net.InetSocketAddress;
import java.net.Socket;

import org.bson.Document;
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
import org.springframework.test.web.servlet.ResultActions;

import jakarta.servlet.http.Cookie;

/** Runs the whole account flow against the MongoDB that CI starts on localhost:27017. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTests {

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
	}

	private ResultActions send(String path, String email, String password) throws Exception {
		return mvc.perform(post("/api/auth/" + path).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
	}

	@Test
	void registerStaysLoggedInThenLogoutEndsTheSession() throws Exception {
		Cookie session = send("register", "Ana@Example.com", "parola123").andExpect(status().isCreated())
				.andReturn().getResponse().getCookie(AuthController.SESSION_COOKIE);
		assertNotNull(session);

		Document stored = mongo.getCollection("users").find().first();
		assertEquals("ana@example.com", stored.getString("email"));
		assertTrue(stored.getString("passwordHash").startsWith("$2"));
		assertFalse(stored.toJson().contains("parola123"));

		mvc.perform(get("/api/auth/me").cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("ana@example.com"));
		mvc.perform(post("/api/auth/logout").cookie(session)).andExpect(status().isNoContent());
		mvc.perform(get("/api/auth/me").cookie(session)).andExpect(status().isUnauthorized());

		send("login", "ana@example.com", "parola123").andExpect(status().isOk());
	}

	@Test
	void theTimeZoneStaysOnTheAccountAcrossLogins() throws Exception {
		Cookie first = send("register", "ana@example.com", "parola123").andExpect(jsonPath("$.timeZone").doesNotExist())
				.andReturn().getResponse().getCookie(AuthController.SESSION_COOKIE);
		mvc.perform(put("/api/auth/me/timezone").cookie(first).contentType(MediaType.APPLICATION_JSON)
				.content("{\"timeZone\":\"America/New_York\"}")).andExpect(status().isOk());
		mvc.perform(post("/api/auth/logout").cookie(first)).andExpect(status().isNoContent());
		send("login", "ana@example.com", "parola123").andExpect(jsonPath("$.timeZone").value("America/New_York"));
	}

	@Test
	void theSameEmailCannotRegisterTwice() throws Exception {
		send("register", "ana@example.com", "parola123").andExpect(status().isCreated());
		send("register", "ANA@example.com", "altaparola9").andExpect(status().isConflict());
		assertEquals(1, mongo.getCollection("users").countDocuments());
	}

	@Test
	void fiveFailedLoginsLockTheAccount() throws Exception {
		send("register", "ana@example.com", "parola123").andExpect(status().isCreated());
		for (int i = 1; i < 5; i++) {
			send("login", "ana@example.com", "gresit123").andExpect(status().isUnauthorized());
		}
		send("login", "ana@example.com", "gresit123").andExpect(status().isTooManyRequests());
		send("login", "ana@example.com", "parola123").andExpect(status().isTooManyRequests());
	}
}
