package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class JwtServiceTests {

	private static final byte[] SECRET = "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8);
	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

	private static JwtService at(Instant time) {
		return new JwtService(SECRET, Clock.fixed(time, ZoneOffset.UTC));
	}

	@Test
	void aTokenIdentifiesTheUserUntilItExpiresAfterSevenDays() {
		String token = at(NOW).issue("user-1");
		var session = at(NOW).verify(token).orElseThrow();
		assertEquals("user-1", session.userId());
		assertEquals(NOW.plus(Duration.ofDays(7)), session.expiresAt());
		assertTrue(at(NOW.plus(Duration.ofDays(7)).minusSeconds(1)).verify(token).isPresent());
		assertTrue(at(NOW.plus(Duration.ofDays(7))).verify(token).isEmpty());
	}

	@Test
	void everyLoginGetsItsOwnTokenId() {
		var service = at(NOW);
		assertNotEquals(service.verify(service.issue("user-1")).orElseThrow().tokenId(),
				service.verify(service.issue("user-1")).orElseThrow().tokenId());
	}

	@Test
	void tamperedOrForeignTokensAreRejected() {
		String token = at(NOW).issue("user-1");
		String[] parts = token.split("\\.");
		String otherPayload = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
				"{\"sub\":\"admin\",\"jti\":\"x\",\"exp\":9999999999}".getBytes(StandardCharsets.UTF_8));
		var otherKey = new JwtService("another-secret-another-secret-123".getBytes(StandardCharsets.UTF_8),
				Clock.fixed(NOW, ZoneOffset.UTC));
		assertTrue(at(NOW).verify(parts[0] + "." + otherPayload + "." + parts[2]).isEmpty());
		assertTrue(otherKey.verify(token).isEmpty());
		assertTrue(at(NOW).verify("eyJhbGciOiJub25lIn0." + parts[1] + ".").isEmpty());
		assertTrue(at(NOW).verify("not-a-token").isEmpty());
		assertTrue(at(NOW).verify(null).isEmpty());
	}

	@Test
	void aShortConfiguredSecretStopsStartup() {
		assertThrows(IllegalStateException.class, () -> JwtService.resolveSecret("too-short"));
		assertEquals(32, JwtService.resolveSecret("").length);
	}
}
