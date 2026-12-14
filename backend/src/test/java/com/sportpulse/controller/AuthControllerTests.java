package com.sportpulse.controller;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.config.AdminAccess;
import com.sportpulse.model.UserAccount;
import com.sportpulse.service.AuthService;
import com.sportpulse.service.AuthService.AuthResult;

import jakarta.servlet.http.Cookie;

@WebMvcTest(AuthController.class)
@Import(AdminAccess.class)
@TestPropertySource(properties = "auth.admin-emails=boss@example.com")
class AuthControllerTests {

	private static final String BODY = "{\"email\":\"ana@example.com\",\"password\":\"parola123\"}";
	private static final UserAccount USER = new UserAccount("u1", "ana@example.com", "$2a$hash", Instant.EPOCH, 0, null, "Europe/Bucharest");

	@Autowired private MockMvc mvc;
	@MockitoBean private AuthService auth;

	@Test
	void registrationCreatesTheAccountAndStartsASevenDaySession() throws Exception {
		when(auth.register("ana@example.com", "parola123")).thenReturn(new AuthResult(USER, "token-1"));
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("ana@example.com"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andExpect(header().string("Set-Cookie", allOf(startsWith("sportpulse_session=token-1"),
						containsString("Max-Age=604800"), containsString("HttpOnly"), containsString("SameSite=Strict"),
						containsString("Path=/api"))));
	}

	@Test
	void loginStartsASession() throws Exception {
		when(auth.login("ana@example.com", "parola123")).thenReturn(new AuthResult(USER, "token-2"));
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isOk())
				.andExpect(header().string("Set-Cookie", startsWith("sportpulse_session=token-2")));
	}

	@Test
	void failedLoginsReturnTheMessageWithoutASession() throws Exception {
		when(auth.login(any(), any())).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email sau parolă incorecte."));
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value("Email sau parolă incorecte."))
				.andExpect(header().doesNotExist("Set-Cookie"));
	}

	@Test
	void meReturnsTheLoggedInUserOr401() throws Exception {
		when(auth.currentUser("token-1")).thenReturn(Optional.of(USER));
		mvc.perform(get("/api/auth/me").cookie(new Cookie("sportpulse_session", "token-1")))
				.andExpect(status().isOk()).andExpect(jsonPath("$.email").value("ana@example.com"));
		mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
	}

	@Test
	void logoutRevokesTheTokenAndClearsTheCookie() throws Exception {
		mvc.perform(post("/api/auth/logout").cookie(new Cookie("sportpulse_session", "token-1")))
				.andExpect(status().isNoContent())
				.andExpect(header().string("Set-Cookie", allOf(startsWith("sportpulse_session=;"), containsString("Max-Age=0"))));
		verify(auth).logout("token-1");
	}

	@Test
	void meIncludesTheAccountTimeZone() throws Exception {
		when(auth.currentUser("token-1")).thenReturn(Optional.of(USER));
		mvc.perform(get("/api/auth/me").cookie(new Cookie("sportpulse_session", "token-1")))
				.andExpect(jsonPath("$.timeZone").value("Europe/Bucharest"));
	}

	@Test
	void theTimeZoneCanOnlyBeChangedWhenLoggedIn() throws Exception {
		mvc.perform(put("/api/auth/me/timezone").contentType(MediaType.APPLICATION_JSON)
				.content("{\"timeZone\":\"UTC\"}")).andExpect(status().isUnauthorized());
		when(auth.currentUser("token-1")).thenReturn(Optional.of(USER));
		when(auth.updateTimeZone(USER, "UTC")).thenReturn(USER.withTimeZone("UTC"));
		mvc.perform(put("/api/auth/me/timezone").cookie(new Cookie("sportpulse_session", "token-1"))
				.contentType(MediaType.APPLICATION_JSON).content("{\"timeZone\":\"UTC\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.timeZone").value("UTC"));
	}

	@Test
	void meSaysWhetherTheAccountIsAnAdmin() throws Exception {
		when(auth.currentUser("token-1")).thenReturn(Optional.of(USER));
		mvc.perform(get("/api/auth/me").cookie(new Cookie("sportpulse_session", "token-1")))
				.andExpect(jsonPath("$.admin").value(false));
		var boss = new UserAccount("u2", "boss@example.com", "$2a$", Instant.EPOCH, 0, null, null);
		when(auth.currentUser("token-2")).thenReturn(Optional.of(boss));
		mvc.perform(get("/api/auth/me").cookie(new Cookie("sportpulse_session", "token-2")))
				.andExpect(jsonPath("$.admin").value(true));
	}
}
