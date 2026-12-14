package com.sportpulse.client;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.config.ApiSportsConfig;
import com.sportpulse.service.ApiRequestUsageService;

@Component
public class ApiSportsClient {

	private static final Pattern PLAN_SEASON_RANGE = Pattern.compile("season, try from (\\d{4}) to (\\d{4})");
	private static final Pattern PLAN_DATE_RANGE = Pattern.compile("try from (\\d{4}-\\d{2}-\\d{2}) to (\\d{4}-\\d{2}-\\d{2})");
	private final RestTemplate restTemplate;
	private final ApiSportsConfig config;
	private final ApiRequestUsageService usage;
	private final ObjectMapper objectMapper = new ObjectMapper();
	@Value("${apisports.automatic-refresh-daily-limit:75}")
	private long automaticRefreshLimit = 75;

	public ApiSportsClient(RestTemplate restTemplate, ApiSportsConfig config, ApiRequestUsageService usage) {
		this.restTemplate = restTemplate;
		this.config = config;
		this.usage = usage;
	}

	public JsonNode get(String sport, String path, Map<String, ?> parameters) throws Exception {
		return get(sport, path, parameters, false);
	}

	public JsonNode getAutomatically(String sport, String path, Map<String, ?> parameters) throws Exception {
		return get(sport, path, parameters, true);
	}

	private JsonNode get(String sport, String path, Map<String, ?> parameters, boolean automatic) throws Exception {
		if (config.getApiKey() == null || config.getApiKey().isBlank()) {
			throw new IllegalStateException("API-Sports key is missing");
		}
		var builder = UriComponentsBuilder.newInstance().scheme("https").host(config.getHost(sport)).path(path);
		parameters.forEach(builder::queryParam);
		HttpHeaders headers = new HttpHeaders();
		headers.set("x-apisports-key", config.getApiKey());
		headers.set("Accept", "application/json");
		var uri = builder.build().encode().toUri();
		if (automatic) {
			if (!usage.reserveAutomaticRequest(sport, automaticRefreshLimit)) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
						"Actualizarea live este temporar limitată.");
			}
		} else {
			usage.recordRequest(sport);
		}
		String raw;
		try {
			raw = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<Void>(headers), String.class).getBody();
		} catch (HttpClientErrorException.TooManyRequests e) {
			throw quotaExceeded();
		}
		if (raw == null) throw new IllegalStateException("Empty provider response");
		var root = objectMapper.readTree(raw);
		validate(root);
		return root;
	}

	/**
	 * Reads the provider's /status for one sport. API-Sports does not count /status against the daily
	 * quota, so it is not recorded in the internal counter either.
	 */
	public JsonNode status(String sport) throws Exception {
		if (config.getApiKey() == null || config.getApiKey().isBlank()) {
			throw new IllegalStateException("API-Sports key is missing");
		}
		var uri = UriComponentsBuilder.newInstance().scheme("https").host(config.getHost(sport)).path("/status")
				.build().toUri();
		HttpHeaders headers = new HttpHeaders();
		headers.set("x-apisports-key", config.getApiKey());
		headers.set("Accept", "application/json");
		String raw = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<Void>(headers), String.class).getBody();
		if (raw == null) throw new IllegalStateException("Empty provider response");
		return objectMapper.readTree(raw);
	}

	private void validate(JsonNode body) {
		if (body == null) throw new IllegalStateException("Empty provider response");
		var errors = body.path("errors");
		if (errors.has("plan")) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, planRestriction(errors.path("plan").asText()));
		}
		if (errors.has("requests")) {
			throw quotaExceeded();
		}
		if (!errors.isEmpty() || !body.path("response").isArray()) {
			throw new IllegalStateException("Provider returned an error");
		}
	}

	private String planRestriction(String providerMessage) {
		var seasons = PLAN_SEASON_RANGE.matcher(providerMessage);
		if (seasons.find()) {
			return "Planul API-Sports nu permite accesul la acest sezon. Sezoane disponibile: " + seasons.group(1)
					+ "–" + seasons.group(2) + ".";
		}
		String message = "Planul API-Sports nu permite accesul la data selectată.";
		var range = PLAN_DATE_RANGE.matcher(providerMessage);
		if (range.find()) {
			try {
				var format = DateTimeFormatter.ofPattern("dd.MM.uuuu");
				return message + " Date disponibile: " + LocalDate.parse(range.group(1)).format(format)
						+ " – " + LocalDate.parse(range.group(2)).format(format) + ".";
			} catch (DateTimeParseException e) {
				// Only return validated dates, never arbitrary provider text.
			}
		}
		return message;
	}

	private ResponseStatusException quotaExceeded() {
		return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
				"Limita de cereri API-Sports a fost atinsă. Încercați din nou mai târziu.");
	}
}
