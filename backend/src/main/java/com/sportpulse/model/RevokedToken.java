package com.sportpulse.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "revoked_tokens")
public record RevokedToken(@Id String id, Instant expiresAt) {
}
