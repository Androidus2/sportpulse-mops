package com.sportpulse.config;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.sportpulse.model.UserAccount;

class AdminAccessTests {

	private static UserAccount user(String email) {
		return new UserAccount("u", email, "$2a$", Instant.EPOCH, 0, null, null);
	}

	@Test
	void onlyListedEmailsAreAdminsIgnoringSpacesAndCase() {
		var admins = new AdminAccess(" Ana@Example.com , ion@example.com,,");
		assertTrue(admins.isAdmin(user("ana@example.com")));
		assertTrue(admins.isAdmin(user("ion@example.com")));
		assertFalse(admins.isAdmin(user("maria@example.com")));
		assertFalse(admins.isAdmin(null));
	}

	@Test
	void anEmptySettingMeansNoAdmins() {
		assertFalse(new AdminAccess("").isAdmin(user("ana@example.com")));
	}
}
