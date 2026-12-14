package com.sportpulse.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.config.AdminAccess;
import com.sportpulse.dto.admin.ApiUsageReport;
import com.sportpulse.service.ApiUsageReportService;
import com.sportpulse.service.AuthService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	private final AuthService auth;
	private final AdminAccess admins;
	private final ApiUsageReportService usage;

	public AdminController(AuthService auth, AdminAccess admins, ApiUsageReportService usage) {
		this.auth = auth;
		this.admins = admins;
		this.usage = usage;
	}

	@GetMapping("/api-usage")
	public ApiUsageReport apiUsage(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token) {
		var user = auth.currentUser(token)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nu sunteți autentificat."));
		if (!admins.isAdmin(user)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pagina este disponibilă doar administratorilor.");
		}
		return usage.report();
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ProblemDetail handleError(ResponseStatusException exception) {
		return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
	}
}
