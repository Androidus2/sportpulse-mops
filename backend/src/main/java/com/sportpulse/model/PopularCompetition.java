package com.sportpulse.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "popular_competitions")
public record PopularCompetition(@Id String id, String sport, long competitionId, String name, Instant createdAt) {
}
