package com.sportpulse.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class ProviderErrors {

	private static final Logger log = LoggerFactory.getLogger(ProviderErrors.class);

	private ProviderErrors() {
	}

	/** A user-facing message: planMessage for plan refusals, the quota message, or fallback for anything else. */
	static String message(Exception e, String planMessage, String fallback) {
		if (e instanceof ResponseStatusException error && error.getReason() != null) {
			return error.getReason().startsWith("Planul API-Sports") ? planMessage : error.getReason();
		}
		log.warn("Provider request failed ({})", e.getClass().getSimpleName());
		return fallback;
	}

	static ResponseStatusException badGateway(Exception e, String planMessage, String fallback) {
		if (e instanceof ResponseStatusException error && error.getStatusCode().value() == 404) return error;
		return new ResponseStatusException(HttpStatus.BAD_GATEWAY, message(e, planMessage, fallback));
	}
}
