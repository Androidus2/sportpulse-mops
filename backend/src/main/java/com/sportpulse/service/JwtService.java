package com.sportpulse.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Issues and checks HS256 JSON Web Tokens that identify one login session. */
@Service
public class JwtService {

	public static final Duration SESSION_LENGTH = Duration.ofDays(7);
	static final int MIN_SECRET_LENGTH = 32;
	private static final Logger log = LoggerFactory.getLogger(JwtService.class);
	private static final String HEADER = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
	private static final ObjectMapper JSON = new ObjectMapper();

	private final byte[] secret;
	private final Clock clock;

	public record Session(String userId, String tokenId, Instant expiresAt) {
	}

	@Autowired
	public JwtService(@Value("${auth.jwt-secret:}") String secret) {
		this(resolveSecret(secret), Clock.systemUTC());
	}

	JwtService(byte[] secret, Clock clock) {
		this.secret = secret.clone();
		this.clock = clock;
	}

	public String issue(String userId) {
		Instant now = clock.instant();
		String payload = "{\"sub\":\"" + requireSafe(userId) + "\",\"jti\":\"" + UUID.randomUUID()
				+ "\",\"iat\":" + now.getEpochSecond()
				+ ",\"exp\":" + now.plus(SESSION_LENGTH).getEpochSecond() + "}";
		String unsigned = HEADER + "." + encode(payload.getBytes(StandardCharsets.UTF_8));
		return unsigned + "." + encode(sign(unsigned));
	}

	public Optional<Session> verify(String token) {
		if (token == null) {
			return Optional.empty();
		}
		String[] parts = token.split("\\.", -1);
		if (parts.length != 3 || !HEADER.equals(parts[0])) {
			return Optional.empty();
		}
		try {
			byte[] signature = Base64.getUrlDecoder().decode(parts[2]);
			if (!MessageDigest.isEqual(sign(parts[0] + "." + parts[1]), signature)) {
				return Optional.empty();
			}
			JsonNode claims = JSON.readTree(Base64.getUrlDecoder().decode(parts[1]));
			Instant expiresAt = Instant.ofEpochSecond(claims.path("exp").asLong(0));
			String userId = claims.path("sub").asText("");
			String tokenId = claims.path("jti").asText("");
			if (userId.isEmpty() || tokenId.isEmpty() || !clock.instant().isBefore(expiresAt)) {
				return Optional.empty();
			}
			return Optional.of(new Session(userId, tokenId, expiresAt));
		} catch (IllegalArgumentException | java.io.IOException e) {
			return Optional.empty();
		}
	}

	private byte[] sign(String data) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret, "HmacSHA256"));
			return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("HmacSHA256 is not available", e);
		}
	}

	private static String encode(byte[] bytes) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private static String requireSafe(String userId) {
		if (userId == null || !userId.matches("[A-Za-z0-9_-]+")) {
			throw new IllegalArgumentException("Unexpected user id format");
		}
		return userId;
	}

	static byte[] resolveSecret(String configured) {
		if (configured == null || configured.isBlank()) {
			log.warn("JWT_SECRET is not set: using a random key, so sessions end when the backend restarts");
			byte[] random = new byte[MIN_SECRET_LENGTH];
			new SecureRandom().nextBytes(random);
			return random;
		}
		if (configured.length() < MIN_SECRET_LENGTH) {
			throw new IllegalStateException("JWT_SECRET must have at least " + MIN_SECRET_LENGTH + " characters");
		}
		return configured.getBytes(StandardCharsets.UTF_8);
	}
}
