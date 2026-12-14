package com.sportpulse.service;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sportpulse.model.RevokedToken;
import com.sportpulse.model.UserAccount;
import com.sportpulse.repository.RevokedTokenRepository;
import com.sportpulse.repository.UserAccountRepository;

@Service
public class AuthService {

	public static final int MAX_FAILED_ATTEMPTS = 5;
	public static final Duration LOCK_DURATION = Duration.ofMinutes(5);
	public static final String AUTO_TIME_ZONE = "auto";
	static final int MAX_PASSWORD_BYTES = 72;

	static final String INVALID_EMAIL = "Adresa de email nu este validă.";
	static final String INVALID_PASSWORD = "Parola trebuie să aibă cel puțin 8 caractere și cel puțin o cifră.";
	static final String PASSWORD_TOO_LONG = "Parola poate avea cel mult 72 de caractere.";
	static final String EMAIL_TAKEN = "Există deja un cont cu această adresă de email.";
	static final String INVALID_CREDENTIALS = "Email sau parolă incorecte.";
	static final String ACCOUNT_LOCKED = "Prea multe încercări eșuate. Contul este blocat timp de 5 minute.";
	static final String INVALID_TIME_ZONE = "Fus orar invalid.";

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);
	private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
	private static final Pattern PASSWORD = Pattern.compile("^(?=.*\\d).{8,}$");

	private final UserAccountRepository users;
	private final RevokedTokenRepository revokedTokens;
	private final PasswordEncoder passwords;
	private final JwtService jwt;
	private final MongoTemplate mongo;
	private final Clock clock;
	private final String unknownUserHash;
	private volatile boolean indexesReady;

	public record AuthResult(UserAccount user, String token) {
	}

	@Autowired
	public AuthService(UserAccountRepository users, RevokedTokenRepository revokedTokens, PasswordEncoder passwords,
			JwtService jwt, MongoTemplate mongo) {
		this(users, revokedTokens, passwords, jwt, mongo, Clock.systemUTC());
	}

	AuthService(UserAccountRepository users, RevokedTokenRepository revokedTokens, PasswordEncoder passwords,
			JwtService jwt, MongoTemplate mongo, Clock clock) {
		this.users = users;
		this.revokedTokens = revokedTokens;
		this.passwords = passwords;
		this.jwt = jwt;
		this.mongo = mongo;
		this.clock = clock;
		this.unknownUserHash = passwords.encode("unknown-user-password-1");
	}

	public AuthResult register(String email, String password) {
		String normalizedEmail = normalizeEmail(email);
		if (normalizedEmail.length() > 254 || !EMAIL.matcher(normalizedEmail).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_EMAIL);
		}
		if (password == null || !PASSWORD.matcher(password).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_PASSWORD);
		}
		if (tooLongForBcrypt(password)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, PASSWORD_TOO_LONG);
		}
		ensureIndexes();
		if (users.existsByEmail(normalizedEmail)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, EMAIL_TAKEN);
		}
		UserAccount saved;
		try {
			saved = users.insert(UserAccount.create(normalizedEmail, passwords.encode(password), clock.instant()));
		} catch (DuplicateKeyException e) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, EMAIL_TAKEN);
		}
		return new AuthResult(saved, jwt.issue(saved.id()));
	}

	public AuthResult login(String email, String password) {
		Optional<UserAccount> found = users.findByEmail(normalizeEmail(email));
		if (found.isEmpty()) {
			// Same BCrypt cost as for a real account, so response time does not reveal registered emails.
			matches(password, unknownUserHash);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS);
		}
		UserAccount user = found.get();
		boolean correctPassword = matches(password, user.passwordHash());
		while (true) {
			Instant now = clock.instant();
			if (user.isLockedAt(now)) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, ACCOUNT_LOCKED);
			}
			int priorFailures = user.lockedUntil() == null ? user.failedLoginAttempts() : 0;
			int failures = correctPassword ? 0 : priorFailures + 1;
			Instant lockedUntil = failures >= MAX_FAILED_ATTEMPTS ? now.plus(LOCK_DURATION) : null;
			int nextFailures = lockedUntil == null ? failures : 0;
			if (!updateLoginState(user, nextFailures, lockedUntil)) {
				// Another request changed the login state. Recheck the lock before retrying.
				user = users.findById(user.id())
						.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS));
				continue;
			}
			if (correctPassword) {
				return new AuthResult(user.withLoginState(0, null), jwt.issue(user.id()));
			}
			if (lockedUntil != null) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, ACCOUNT_LOCKED);
			}
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS);
		}
	}

	private boolean updateLoginState(UserAccount user, int failures, Instant lockedUntil) {
		Criteria priorState = Criteria.where("_id").is(user.id()).and("lockedUntil").is(user.lockedUntil())
				.and("failedLoginAttempts");
		if (user.failedLoginAttempts() == 0) {
			priorState.in(0, null);
		} else {
			priorState.is(user.failedLoginAttempts());
		}
		Update nextState = Update.update("failedLoginAttempts", failures).set("lockedUntil", lockedUntil);
		return mongo.updateFirst(Query.query(priorState), nextState, UserAccount.class).getMatchedCount() == 1;
	}

	public Optional<UserAccount> currentUser(String token) {
		return jwt.verify(token)
				.filter(session -> !revokedTokens.existsById(session.tokenId()))
				.flatMap(session -> users.findById(session.userId()));
	}

	/** Saves the time zone on the account only, so login counters changed meanwhile are not overwritten. */
	public UserAccount updateTimeZone(UserAccount user, String timeZone) {
		String value = timeZone == null || timeZone.isBlank() ? AUTO_TIME_ZONE : timeZone.trim();
		if (!value.equals(AUTO_TIME_ZONE) && !ZoneId.getAvailableZoneIds().contains(value)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_TIME_ZONE);
		}
		mongo.updateFirst(Query.query(Criteria.where("_id").is(user.id())), Update.update("timeZone", value),
				UserAccount.class);
		return user.withTimeZone(value);
	}

	public void logout(String token) {
		jwt.verify(token).ifPresent(session -> {
			ensureIndexes();
			revokedTokens.save(new RevokedToken(session.tokenId(), session.expiresAt()));
		});
	}

	static String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}

	private boolean matches(String password, String hash) {
		return password != null && !tooLongForBcrypt(password) && passwords.matches(password, hash);
	}

	private static boolean tooLongForBcrypt(String password) {
		return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
	}

	private void ensureIndexes() {
		if (indexesReady) {
			return;
		}
		try {
			mongo.indexOps(UserAccount.class).createIndex(new Index("email", Sort.Direction.ASC).unique());
			mongo.indexOps(RevokedToken.class).createIndex(new Index("expiresAt", Sort.Direction.ASC).expire(Duration.ZERO));
			indexesReady = true;
		} catch (RuntimeException e) {
			log.warn("Auth indexes could not be created yet ({})", e.getClass().getSimpleName());
		}
	}
}
