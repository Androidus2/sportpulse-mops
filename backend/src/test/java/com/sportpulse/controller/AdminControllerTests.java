package com.sportpulse.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sportpulse.config.AdminAccess;
import com.sportpulse.dto.admin.ApiUsageReport;
import com.sportpulse.model.UserAccount;
import com.sportpulse.service.ApiUsageReportService;
import com.sportpulse.service.AuthService;

import jakarta.servlet.http.Cookie;

@WebMvcTest(AdminController.class)
@Import(AdminAccess.class)
@TestPropertySource(properties = "auth.admin-emails=boss@example.com")
class AdminControllerTests {

	@MockitoBean private com.sportpulse.service.ContentSettingsService contentSettings;

	@Autowired private MockMvc mvc;
	@MockitoBean private AuthService auth;
	@MockitoBean private ApiUsageReportService usage;

	private static UserAccount user(String email) {
		return new UserAccount("u", email, "$2a$", Instant.EPOCH, 0, null, null);
	}

	@Test
	void visitorsGet401AndNormalUsers403() throws Exception {
		mvc.perform(get("/api/admin/api-usage")).andExpect(status().isUnauthorized());
		when(auth.currentUser("t")).thenReturn(Optional.of(user("ana@example.com")));
		mvc.perform(get("/api/admin/api-usage").cookie(new Cookie("sportpulse_session", "t")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.detail").value("Pagina este disponibilă doar administratorilor."));
		verifyNoInteractions(usage);
	}

	@Test
	void adminsSeeTheReport() throws Exception {
		when(auth.currentUser("t")).thenReturn(Optional.of(user("boss@example.com")));
		when(usage.report()).thenReturn(new ApiUsageReport(List.of(), 80, Instant.EPOCH));
		mvc.perform(get("/api/admin/api-usage").cookie(new Cookie("sportpulse_session", "t")))
				.andExpect(status().isOk()).andExpect(jsonPath("$.warningPercent").value(80));
	}

	@Test
	void onlyAdminsChangeSportsAndPopularCompetitions() throws Exception {
		when(auth.currentUser("t")).thenReturn(Optional.of(user("ana@example.com")));
		mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/admin/sports/hockey")
				.cookie(new Cookie("sportpulse_session", "t")).contentType("application/json")
				.content("{\"enabled\":false}")).andExpect(status().isForbidden());
		verifyNoInteractions(contentSettings);

		when(auth.currentUser("a")).thenReturn(Optional.of(user("boss@example.com")));
		var settings = new com.sportpulse.dto.settings.SiteSettings(List.of(), List.of());
		when(contentSettings.setSportEnabled("hockey", false)).thenReturn(settings);
		when(contentSettings.addPopular("football", 283, "Liga I")).thenReturn(settings);
		when(contentSettings.removePopular("football", 283)).thenReturn(settings);
		mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/admin/sports/hockey")
				.cookie(new Cookie("sportpulse_session", "a")).contentType("application/json")
				.content("{\"enabled\":false}")).andExpect(status().isOk());
		mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/admin/popular/football/283")
				.cookie(new Cookie("sportpulse_session", "a")).contentType("application/json")
				.content("{\"name\":\"Liga I\"}")).andExpect(status().isOk());
		mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/admin/popular/football/283")
				.cookie(new Cookie("sportpulse_session", "a"))).andExpect(status().isOk());
		verify(contentSettings).setSportEnabled("hockey", false);
		verify(contentSettings).addPopular("football", 283, "Liga I");
		verify(contentSettings).removePopular("football", 283);
	}
}
