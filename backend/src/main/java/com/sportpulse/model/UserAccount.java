package com.sportpulse.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public record UserAccount(@Id String id, String email, String passwordHash, Instant createdAt,
		int failedLoginAttempts, Instant lockedUntil) {

	public static UserAccount create(String email, String passwordHash, Instant createdAt) {
		return new UserAccount(null, email, passwordHash, createdAt, 0, null);
	}

	public UserAccount withId(String id) {
		return new UserAccount(id, email, passwordHash, createdAt, failedLoginAttempts, lockedUntil);
	}

	public UserAccount withLoginState(int failedLoginAttempts, Instant lockedUntil) {
		return new UserAccount(id, email, passwordHash, createdAt, failedLoginAttempts, lockedUntil);
	}

	public boolean isLockedAt(Instant now) {
		return lockedUntil != null && now.isBefore(lockedUntil);
	}
}
