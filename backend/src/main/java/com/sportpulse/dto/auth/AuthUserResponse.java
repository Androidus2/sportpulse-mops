package com.sportpulse.dto.auth;

import com.sportpulse.model.UserAccount;

/** timeZone: an IANA zone, "auto" for automatic detection, or null when the account has never chosen. */
public record AuthUserResponse(String email, String timeZone) {

	public static AuthUserResponse of(UserAccount user) {
		return new AuthUserResponse(user.email(), user.timeZone());
	}
}
