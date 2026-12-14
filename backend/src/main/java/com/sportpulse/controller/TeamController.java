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

import com.sportpulse.dto.players.SquadResponse;
import com.sportpulse.dto.teams.TeamResponse;
import com.sportpulse.service.SquadService;
import com.sportpulse.service.TeamService;
import com.sportpulse.service.ContentSettingsService;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

	private final ContentSettingsService settings;

	private final TeamService service;

	private final SquadService squads;

	public TeamController(TeamService service, SquadService squads, ContentSettingsService settings) {
		this.settings = settings;
		this.service = service;
		this.squads = squads;
	}

	@GetMapping("/{sport}/{id}")
	public TeamResponse getTeam(@PathVariable String sport, @PathVariable long id) {
		validate(sport, id);
		return service.getTeam(sport, id);
	}

	@GetMapping("/{sport}/{id}/squad")
	public SquadResponse getSquad(@PathVariable String sport, @PathVariable long id) {
		validate(sport, id);
		return squads.getSquad(sport, id);
	}

	private void validate(String sport, long id) {
		if (!Set.of("football", "basketball", "hockey").contains(sport) || id <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sport sau identificator de echipă invalid.");
		}
		settings.requireEnabled(sport);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ProblemDetail handleError(ResponseStatusException exception) {
		return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
	}
}
