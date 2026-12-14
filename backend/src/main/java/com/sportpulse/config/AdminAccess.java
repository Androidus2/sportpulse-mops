package com.sportpulse.config;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.sportpulse.model.UserAccount;

/** Admins are the accounts whose email is listed in ADMIN_EMAILS (comma-separated). */
@Component
public class AdminAccess {

	private final Set<String> adminEmails;

	public AdminAccess(@Value("${auth.admin-emails:}") String adminEmails) {
		this.adminEmails = Arrays.stream(adminEmails.split(",")).map(email -> email.trim().toLowerCase(Locale.ROOT))
				.filter(email -> !email.isEmpty()).collect(Collectors.toUnmodifiableSet());
	}

	public boolean isAdmin(UserAccount user) {
		return user != null && user.email() != null && adminEmails.contains(user.email());
	}
}
