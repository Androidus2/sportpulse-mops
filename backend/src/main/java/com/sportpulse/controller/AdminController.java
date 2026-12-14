package com.sportpulse.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.config.AdminAccess;
import com.sportpulse.dto.admin.ApiUsageReport;
import com.sportpulse.dto.settings.PopularRequest;
import com.sportpulse.dto.settings.SiteSettings;
import com.sportpulse.dto.settings.SportToggleRequest;
import com.sportpulse.service.ApiUsageReportService;
import com.sportpulse.service.AuthService;
import com.sportpulse.service.ContentSettingsService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	private final AuthService auth;
	private final AdminAccess admins;
	private final ApiUsageReportService usage;
	private final ContentSettingsService settings;

	public AdminController(AuthService auth, AdminAccess admins, ApiUsageReportService usage,
			ContentSettingsService settings) {
		this.auth = auth;
		this.admins = admins;
		this.usage = usage;
		this.settings = settings;
	}

	@GetMapping("/api-usage")
	public ApiUsageReport apiUsage(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token) {
		requireAdmin(token);
		return usage.report();
	}

	@PutMapping("/sports/{sport}")
	public SiteSettings setSport(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token,
			@PathVariable String sport, @RequestBody SportToggleRequest request) {
		requireAdmin(token);
		return settings.setSportEnabled(sport, request.enabled());
	}

	@PutMapping("/popular/{sport}/{id}")
	public SiteSettings addPopular(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token,
			@PathVariable String sport, @PathVariable long id, @RequestBody PopularRequest request) {
		requireAdmin(token);
		return settings.addPopular(sport, id, request.name());
	}

	@DeleteMapping("/popular/{sport}/{id}")
	public SiteSettings removePopular(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token,
			@PathVariable String sport, @PathVariable long id) {
		requireAdmin(token);
		return settings.removePopular(sport, id);
	}

	private void requireAdmin(String token) {
		var user = auth.currentUser(token)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nu sunteți autentificat."));
		if (!admins.isAdmin(user)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pagina este disponibilă doar administratorilor.");
		}
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ProblemDetail handleError(ResponseStatusException exception) {
		return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
	}
}
