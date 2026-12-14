package com.sportpulse.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** A raw API-Sports response body, kept after expiry so it can serve as a fallback. */
@Document(collection = "cached_provider_responses")
public record CachedProviderResponse(@Id String id, String body, Instant fetchedAt, Instant expiresAt) {
}
