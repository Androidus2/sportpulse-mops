package com.sportpulse.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.config.AdminAccess;
import com.sportpulse.dto.auth.AuthRequest;
import com.sportpulse.dto.auth.AuthUserResponse;
import com.sportpulse.dto.auth.TimeZoneRequest;
import com.sportpulse.model.UserAccount;
import com.sportpulse.service.AuthService;
import com.sportpulse.service.AuthService.AuthResult;
import com.sportpulse.service.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	public static final String SESSION_COOKIE = "sportpulse_session";

	private final AuthService auth;
	private final AdminAccess admins;
	private final boolean secureCookie;

	public AuthController(AuthService auth, AdminAccess admins,
			@Value("${auth.cookie-secure:false}") boolean secureCookie) {
		this.auth = auth;
		this.admins = admins;
		this.secureCookie = secureCookie;
	}

	@PostMapping("/register")
	public ResponseEntity<AuthUserResponse> register(@RequestBody AuthRequest request) {
		return withSession(HttpStatus.CREATED, auth.register(request.email(), request.password()));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthUserResponse> login(@RequestBody AuthRequest request) {
		return withSession(HttpStatus.OK, auth.login(request.email(), request.password()));
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@CookieValue(name = SESSION_COOKIE, required = false) String token) {
		auth.logout(token);
		return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", 0).toString()).build();
	}

	@GetMapping("/me")
	public AuthUserResponse me(@CookieValue(name = SESSION_COOKIE, required = false) String token) {
		var user = currentUser(token);
		return AuthUserResponse.of(user, admins.isAdmin(user));
	}

	@PutMapping("/me/timezone")
	public AuthUserResponse updateTimeZone(@CookieValue(name = SESSION_COOKIE, required = false) String token,
			@RequestBody TimeZoneRequest request) {
		var user = auth.updateTimeZone(currentUser(token), request.timeZone());
		return AuthUserResponse.of(user, admins.isAdmin(user));
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ProblemDetail handleError(ResponseStatusException exception) {
		return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
	}

	private UserAccount currentUser(String token) {
		return auth.currentUser(token)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nu sunteți autentificat."));
	}

	private ResponseEntity<AuthUserResponse> withSession(HttpStatus status, AuthResult result) {
		return ResponseEntity.status(status)
				.header(HttpHeaders.SET_COOKIE, cookie(result.token(), JwtService.SESSION_LENGTH.toSeconds()).toString())
				.body(AuthUserResponse.of(result.user(), admins.isAdmin(result.user())));
	}

	private ResponseCookie cookie(String value, long maxAgeSeconds) {
		return ResponseCookie.from(SESSION_COOKIE, value).httpOnly(true).secure(secureCookie).sameSite("Strict")
				.path("/api").maxAge(maxAgeSeconds).build();
	}
}
