package com.sportpulse.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.sportpulse.dto.teams.TeamResponse;

@Document(collection = "cached_teams")
public record CachedTeam(@Id String id, TeamResponse data, Instant expiresAt) {
}
