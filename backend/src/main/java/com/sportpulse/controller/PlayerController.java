package com.sportpulse.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.dto.players.PlayerResponse;
import com.sportpulse.service.ContentSettingsService;
import com.sportpulse.service.PlayerService;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

	private final PlayerService service;
	private final ContentSettingsService settings;

	public PlayerController(PlayerService service, ContentSettingsService settings) {
		this.service = service;
		this.settings = settings;
	}

	@GetMapping("/{sport}/{id}")
	public PlayerResponse getPlayer(@PathVariable String sport, @PathVariable long id,
			@RequestParam(required = false) Integer season) {
		if (id <= 0 || (season != null && (season < 1990 || season > 2100))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificator de jucător sau sezon invalid.");
		}
		if (!sport.equals("football")) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Profilurile jucătorilor sunt disponibile momentan doar pentru fotbal.");
		}
		settings.requireEnabled(sport);
		return service.getPlayer(sport, id, season);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ProblemDetail handleError(ResponseStatusException exception) {
		return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
	}
}
