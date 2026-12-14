package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.mongodb.client.result.UpdateResult;
import com.sportpulse.model.RevokedToken;
import com.sportpulse.model.UserAccount;
import com.sportpulse.repository.RevokedTokenRepository;
import com.sportpulse.repository.UserAccountRepository;

class AuthServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder(4);
	private static final String PASSWORD = "parola123";

	private final UserAccountRepository users = mock(UserAccountRepository.class);
	private final RevokedTokenRepository revoked = mock(RevokedTokenRepository.class);
	private final MongoTemplate mongo = mock(MongoTemplate.class);
	private final JwtService jwt = new JwtService("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8),
			Clock.fixed(NOW, ZoneOffset.UTC));

	AuthServiceTests() {
		when(mongo.indexOps(any(Class.class))).thenReturn(mock(IndexOperations.class));
		when(users.insert(any(UserAccount.class))).thenAnswer(call -> ((UserAccount) call.getArgument(0)).withId("u1"));
		when(mongo.updateFirst(any(Query.class), any(Update.class), eq(UserAccount.class)))
				.thenReturn(UpdateResult.acknowledged(1, 1L, null));
	}

	private AuthService serviceAt(Instant time) {
		return new AuthService(users, revoked, BCRYPT, jwt, mongo, Clock.fixed(time, ZoneOffset.UTC));
	}

	private UserAccount existing(int failures, Instant lockedUntil) {
		var user = new UserAccount("u1", "ana@example.com", BCRYPT.encode(PASSWORD), NOW, failures, lockedUntil, null);
		when(users.findByEmail("ana@example.com")).thenReturn(Optional.of(user));
		when(users.findById("u1")).thenReturn(Optional.of(user));
		return user;
	}

	private static HttpStatus statusOf(Runnable call) {
		return HttpStatus.valueOf(assertThrows(ResponseStatusException.class, call::run).getStatusCode().value());
	}

	private void assertLoginStateWritten(int failures, Instant lockedUntil) {
		var update = ArgumentCaptor.forClass(Update.class);
		verify(mongo).updateFirst(any(Query.class), update.capture(), eq(UserAccount.class));
		var fields = update.getValue().getUpdateObject().get("$set", Document.class);
		assertEquals(new Document("failedLoginAttempts", failures).append("lockedUntil", lockedUntil), fields);
	}

	@Test
	void registrationStoresOnlyABcryptHashAndLogsTheUserIn() {
		var result = serviceAt(NOW).register("  Ana@Example.COM ", PASSWORD);
		var saved = ArgumentCaptor.forClass(UserAccount.class);
		verify(users).insert(saved.capture());
		assertEquals("ana@example.com", saved.getValue().email());
		assertNotEquals(PASSWORD, saved.getValue().passwordHash());
		assertTrue(saved.getValue().passwordHash().startsWith("$2"));
		assertTrue(BCRYPT.matches(PASSWORD, saved.getValue().passwordHash()));
		assertEquals("u1", jwt.verify(result.token()).orElseThrow().userId());
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "ana", "ana@", "ana@example", "ana @example.com", "@example.com" })
	void invalidEmailsAreRejected(String email) {
		assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> serviceAt(NOW).register(email, PASSWORD)));
		verify(users, never()).insert(any(UserAccount.class));
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "short1", "abcdefgh", "1234567" })
	void passwordsNeedEightCharactersAndADigit(String password) {
		assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> serviceAt(NOW).register("ana@example.com", password)));
		verify(users, never()).insert(any(UserAccount.class));
	}

	@Test
	void passwordsLongerThanBcryptCanCheckAreRejected() {
		assertEquals(HttpStatus.BAD_REQUEST,
				statusOf(() -> serviceAt(NOW).register("ana@example.com", "1" + "a".repeat(72))));
	}

	@Test
	void anEmailCanOnlyBeRegisteredOnce() {
		when(users.existsByEmail("ana@example.com")).thenReturn(true);
		assertEquals(HttpStatus.CONFLICT, statusOf(() -> serviceAt(NOW).register("ANA@example.com", PASSWORD)));
		verify(users, never()).insert(any(UserAccount.class));
	}

	@Test
	void aConcurrentDuplicateCaughtByTheUniqueIndexIsAlsoAConflict() {
		when(users.insert(any(UserAccount.class))).thenThrow(new DuplicateKeyException("email"));
		assertEquals(HttpStatus.CONFLICT, statusOf(() -> serviceAt(NOW).register("ana@example.com", PASSWORD)));
	}

	@Test
	void correctCredentialsLogInWithANormalisedEmail() {
		existing(0, null);
		var result = serviceAt(NOW).login(" ANA@example.com", PASSWORD);
		assertEquals("ana@example.com", result.user().email());
		assertTrue(jwt.verify(result.token()).isPresent());
	}

	@Test
	void aWrongPasswordAndAnUnknownEmailGetTheSameGenericMessage() {
		existing(0, null);
		var wrongPassword = assertThrows(ResponseStatusException.class,
				() -> serviceAt(NOW).login("ana@example.com", "gresit123"));
		var unknownEmail = assertThrows(ResponseStatusException.class,
				() -> serviceAt(NOW).login("nimeni@example.com", PASSWORD));
		assertEquals(HttpStatus.UNAUTHORIZED.value(), wrongPassword.getStatusCode().value());
		assertEquals(wrongPassword.getStatusCode(), unknownEmail.getStatusCode());
		assertEquals(wrongPassword.getReason(), unknownEmail.getReason());
		assertEquals(AuthService.INVALID_CREDENTIALS, unknownEmail.getReason());
	}

	@Test
	void theFifthConsecutiveFailureLocksTheAccountForFiveMinutes() {
		existing(4, null);
		assertEquals(HttpStatus.TOO_MANY_REQUESTS, statusOf(() -> serviceAt(NOW).login("ana@example.com", "gresit123")));
		assertLoginStateWritten(0, NOW.plus(AuthService.LOCK_DURATION));
	}

	@Test
	void failuresBeforeTheFifthOnlyCountUp() {
		existing(3, null);
		assertEquals(HttpStatus.UNAUTHORIZED, statusOf(() -> serviceAt(NOW).login("ana@example.com", "gresit123")));
		assertLoginStateWritten(4, null);
	}

	@Test
	void aLockedAccountRefusesEvenTheCorrectPasswordUntilTheLockEnds() {
		existing(0, NOW.plus(AuthService.LOCK_DURATION));
		assertEquals(HttpStatus.TOO_MANY_REQUESTS, statusOf(() -> serviceAt(NOW.plusSeconds(299)).login("ana@example.com", PASSWORD)));
		verify(mongo, never()).updateFirst(any(Query.class), any(Update.class), eq(UserAccount.class));
		var result = serviceAt(NOW.plus(AuthService.LOCK_DURATION)).login("ana@example.com", PASSWORD);
		assertEquals(0, result.user().failedLoginAttempts());
		assertNull(result.user().lockedUntil());
	}

	@Test
	void afterALockEndsTheCountStartsAgain() {
		existing(0, NOW);
		assertEquals(HttpStatus.UNAUTHORIZED, statusOf(() -> serviceAt(NOW.plusSeconds(1)).login("ana@example.com", "gresit123")));
		assertLoginStateWritten(1, null);
	}

	@Test
	void aSuccessfulLoginResetsTheFailureCount() {
		existing(3, null);
		serviceAt(NOW).login("ana@example.com", PASSWORD);
		assertLoginStateWritten(0, null);
	}

	@Test
	void aConflictingFailureRetriesAgainstTheNewCount() {
		var user = existing(3, null);
		when(users.findById(user.id())).thenReturn(Optional.of(user.withLoginState(4, null)));
		when(mongo.updateFirst(any(Query.class), any(Update.class), eq(UserAccount.class)))
				.thenReturn(UpdateResult.acknowledged(0, 0L, null), UpdateResult.acknowledged(1, 1L, null));

		assertEquals(HttpStatus.TOO_MANY_REQUESTS, statusOf(() -> serviceAt(NOW).login(user.email(), "gresit123")));

		var queries = ArgumentCaptor.forClass(Query.class);
		var updates = ArgumentCaptor.forClass(Update.class);
		verify(mongo, times(2)).updateFirst(queries.capture(), updates.capture(), eq(UserAccount.class));
		assertEquals(3, queries.getAllValues().getFirst().getQueryObject().getInteger("failedLoginAttempts"));
		assertEquals(4, queries.getValue().getQueryObject().getInteger("failedLoginAttempts"));
		var fields = updates.getValue().getUpdateObject().get("$set", Document.class);
		assertEquals(NOW.plus(AuthService.LOCK_DURATION), fields.get("lockedUntil"));
	}

	@Test
	void aSuccessfulPasswordCheckCannotClearAConcurrentLock() {
		var user = existing(4, null);
		when(users.findById(user.id())).thenReturn(Optional.of(user.withLoginState(0, NOW.plus(AuthService.LOCK_DURATION))));
		when(mongo.updateFirst(any(Query.class), any(Update.class), eq(UserAccount.class)))
				.thenReturn(UpdateResult.acknowledged(0, 0L, null));

		assertEquals(HttpStatus.TOO_MANY_REQUESTS, statusOf(() -> serviceAt(NOW).login(user.email(), PASSWORD)));
		verify(mongo).updateFirst(any(Query.class), any(Update.class), eq(UserAccount.class));
	}

	@Test
	void logoutRevokesTheTokenSoItNoLongerIdentifiesTheUser() {
		existing(0, null);
		var service = serviceAt(NOW);
		String token = service.login("ana@example.com", PASSWORD).token();
		assertTrue(service.currentUser(token).isPresent());

		service.logout(token);
		var stored = ArgumentCaptor.forClass(RevokedToken.class);
		verify(revoked).save(stored.capture());
		assertEquals(jwt.verify(token).orElseThrow().tokenId(), stored.getValue().id());
		assertEquals(NOW.plus(JwtService.SESSION_LENGTH), stored.getValue().expiresAt());

		when(revoked.existsById(stored.getValue().id())).thenReturn(true);
		assertTrue(service.currentUser(token).isEmpty());
	}

	@Test
	void logoutWithoutAValidTokenDoesNothing() {
		serviceAt(NOW).logout(null);
		serviceAt(NOW).logout("garbage");
		verifyNoInteractions(revoked);
	}

	@ParameterizedTest
	@ValueSource(strings = { "Europe/Bucharest", "America/St_Johns", "auto" })
	void theTimeZoneIsSavedOnTheAccountOnly(String zone) {
		var user = existing(2, null);
		var updated = serviceAt(NOW).updateTimeZone(user, zone);
		assertEquals(zone, updated.timeZone());
		var update = ArgumentCaptor.forClass(org.springframework.data.mongodb.core.query.Update.class);
		verify(mongo).updateFirst(any(org.springframework.data.mongodb.core.query.Query.class), update.capture(),
				eq(UserAccount.class));
		var set = update.getValue().getUpdateObject().get("$set", org.bson.Document.class);
		assertEquals(java.util.Set.of("timeZone"), set.keySet());
		assertEquals(zone, set.getString("timeZone"));
	}

	@Test
	void emptyMeansAutomaticAndUnknownZonesAreRejected() {
		var user = existing(0, null);
		assertEquals("auto", serviceAt(NOW).updateTimeZone(user, "").timeZone());
		assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> serviceAt(NOW).updateTimeZone(user, "Mars/Olympus")));
		assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> serviceAt(NOW).updateTimeZone(user, "+03:00")));
	}
}
