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
}
