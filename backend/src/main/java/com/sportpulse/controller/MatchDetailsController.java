package com.sportpulse.controller;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.dto.fixtures.MatchDetailsResponse;
import com.sportpulse.dto.players.LineupsResponse;
import com.sportpulse.service.LineupsService;
import com.sportpulse.service.MatchDetailsService;
import com.sportpulse.service.ContentSettingsService;

@RestController
@RequestMapping("/api/matches")
public class MatchDetailsController {

	private final ContentSettingsService settings;

	private final MatchDetailsService service;

	private final LineupsService lineups;

	public MatchDetailsController(MatchDetailsService service, LineupsService lineups,
			ContentSettingsService settings) {
		this.settings = settings;
		this.service = service;
		this.lineups = lineups;
	}

	@GetMapping("/{sport}/{id}")
	public MatchDetailsResponse getMatch(@PathVariable String sport, @PathVariable long id) {
		validate(sport, id);
		return service.getMatch(sport, id);
	}

	@GetMapping("/{sport}/{id}/lineups")
	public LineupsResponse getLineups(@PathVariable String sport, @PathVariable long id) {
		validate(sport, id);
		return lineups.getLineups(sport, id);
	}

	private void validate(String sport, long id) {
		if (!Set.of("football", "basketball", "hockey").contains(sport) || id <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sport sau identificator de meci invalid.");
		}
		settings.requireEnabled(sport);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ProblemDetail handleError(ResponseStatusException exception) {
		return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
	}
}
