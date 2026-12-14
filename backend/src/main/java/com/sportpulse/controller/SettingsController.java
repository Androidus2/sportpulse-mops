package com.sportpulse.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sportpulse.dto.settings.SiteSettings;
import com.sportpulse.service.ContentSettingsService;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

	private final ContentSettingsService settings;

	public SettingsController(ContentSettingsService settings) {
		this.settings = settings;
	}

	@GetMapping
	public SiteSettings settings() {
		return settings.settings();
	}
}
