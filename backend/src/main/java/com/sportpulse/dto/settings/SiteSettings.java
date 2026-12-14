package com.sportpulse.dto.settings;

import java.util.List;

public record SiteSettings(List<SportState> sports, List<Popular> popularCompetitions) {

	public record SportState(String id, boolean enabled) {
	}

	public record Popular(String sport, long id, String name) {
	}
}
