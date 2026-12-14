package com.sportpulse.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "favorites")
public record Favorite(@Id String id, String userId, String type, String sport, long itemId, String name,
		String logo, Instant createdAt) {
}
