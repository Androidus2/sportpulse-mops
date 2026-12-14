package com.sportpulse.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.dto.favorites.FavoriteRequest;
import com.sportpulse.dto.favorites.FavoriteResponse;
import com.sportpulse.service.AuthService;
import com.sportpulse.service.FavoritesService;

@RestController
@RequestMapping("/api/favorites")
public class FavoritesController {

	private final AuthService auth;
	private final FavoritesService favorites;

	public FavoritesController(AuthService auth, FavoritesService favorites) {
		this.auth = auth;
		this.favorites = favorites;
	}

	@GetMapping
	public List<FavoriteResponse> list(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token) {
		return favorites.list(userId(token)).stream().map(FavoriteResponse::of).toList();
	}

	@PutMapping("/{type}/{sport}/{id}")
	public FavoriteResponse add(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token,
			@PathVariable String type, @PathVariable String sport, @PathVariable long id,
			@RequestBody FavoriteRequest request) {
		return FavoriteResponse.of(favorites.add(userId(token), type, sport, id, request.name(), request.logo()));
	}

	@DeleteMapping("/{type}/{sport}/{id}")
	public ResponseEntity<Void> remove(@CookieValue(name = AuthController.SESSION_COOKIE, required = false) String token,
			@PathVariable String type, @PathVariable String sport, @PathVariable long id) {
		favorites.remove(userId(token), type, sport, id);
		return ResponseEntity.noContent().build();
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ProblemDetail handleError(ResponseStatusException exception) {
		return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
	}

	private String userId(String token) {
		return auth.currentUser(token).map(user -> user.id())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
						"Autentificați-vă pentru a salva favorite."));
	}
}
