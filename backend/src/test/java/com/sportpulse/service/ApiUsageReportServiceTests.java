package com.sportpulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpulse.client.ApiSportsClient;
import com.sportpulse.dto.admin.ApiUsageReport.SportUsage;
import com.sportpulse.model.ApiRequestUsage;

class ApiUsageReportServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");
	private final ObjectMapper mapper = new ObjectMapper();
	private final MongoTemplate mongo = mock(MongoTemplate.class);
	private final ApiSportsClient client = mock(ApiSportsClient.class);
	private final ApiUsageReportService service = new ApiUsageReportService(mongo, client, 100,
			Clock.fixed(NOW, ZoneOffset.UTC));

	private static ApiRequestUsage usage(String date, String sport, long requests) {
		return new ApiRequestUsage(date + ":" + sport, sport, date, requests, NOW);
	}

	private void status(String sport, String json) throws Exception {
		when(client.status(sport)).thenReturn(mapper.readTree(json));
	}

	private static SportUsage sport(List<SportUsage> sports, String id) {
		return sports.stream().filter(s -> s.sport().equals(id)).findFirst().orElseThrow();
	}

	@Test
	void showsTodayAndTheLastSevenUtcDaysPerSportFromTheInternalCounter() throws Exception {
		when(mongo.find(any(Query.class), eq(ApiRequestUsage.class))).thenReturn(List.of(
				usage("2026-12-14", "football", 12), usage("2026-12-08", "football", 3),
				usage("2026-12-13", "hockey", 40)));
		status("football", "{\"errors\":[],\"response\":{\"requests\":{\"current\":12,\"limit_day\":100}}}");
		status("basketball", "{\"errors\":[],\"response\":{\"requests\":{\"current\":0,\"limit_day\":100}}}");
		status("hockey", "{\"errors\":[],\"response\":{\"requests\":{\"current\":0,\"limit_day\":100}}}");

		var report = service.report();
		var query = ArgumentCaptor.forClass(Query.class);
		verify(mongo).find(query.capture(), eq(ApiRequestUsage.class));
		assertEquals(List.of("2026-12-08", "2026-12-09", "2026-12-10", "2026-12-11", "2026-12-12", "2026-12-13",
				"2026-12-14"), query.getValue().getQueryObject().get("date", org.bson.Document.class).get("$in"));

		var football = sport(report.sports(), "football");
		assertEquals(7, football.days().size());
		assertEquals(3, football.days().getFirst().requests());
		assertEquals(12, football.usedToday());
		assertEquals(12L, football.providerUsedToday());
		assertEquals(88, football.remaining());
		assertEquals(12, football.percentUsed());
		assertFalse(football.warning());
		assertEquals(40, sport(report.sports(), "hockey").days().get(5).requests());
		assertEquals(0, sport(report.sports(), "hockey").usedToday());
	}

	@Test
	void warnsFromEightyPercentUsingTheHigherOfTheTwoCounts() throws Exception {
		when(mongo.find(any(Query.class), eq(ApiRequestUsage.class))).thenReturn(List.of(
				usage("2026-12-14", "football", 79), usage("2026-12-14", "basketball", 10)));
		status("football", "{\"errors\":[],\"response\":{\"requests\":{\"current\":79,\"limit_day\":100}}}");
		status("basketball", "{\"errors\":[],\"response\":{\"requests\":{\"current\":85,\"limit_day\":100}}}");
		status("hockey", "{\"errors\":[],\"response\":{\"requests\":{\"current\":0,\"limit_day\":100}}}");

		var report = service.report();
		assertFalse(sport(report.sports(), "football").warning());
		var basketball = sport(report.sports(), "basketball");
		assertEquals(10, basketball.usedToday());
		assertEquals(85L, basketball.providerUsedToday());
		assertEquals(85, basketball.percentUsed());
		assertEquals(15, basketball.remaining());
		assertTrue(basketball.warning());
	}

	@Test
	void aSuspendedAccountOrMissingKeyIsReportedAndTheDefaultLimitIsUsed() throws Exception {
		when(mongo.find(any(Query.class), eq(ApiRequestUsage.class))).thenReturn(List.of(
				usage("2026-12-14", "football", 80)));
		status("football", "{\"errors\":{\"access\":\"Your account is suspended\"},\"response\":[]}");
		status("basketball", "{\"errors\":{\"token\":\"Error/Missing application key\"},\"response\":[]}");
		when(client.status("hockey")).thenThrow(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE));

		var report = service.report();
		var football = sport(report.sports(), "football");
		assertEquals(ApiUsageReportService.ACCOUNT_INACTIVE, football.providerError());
		assertNull(football.providerUsedToday());
		assertEquals(100, football.dailyLimit());
		assertFalse(football.limitFromProvider());
		assertTrue(football.warning());
		assertEquals(ApiUsageReportService.KEY_REJECTED, sport(report.sports(), "basketball").providerError());
		assertEquals(ApiUsageReportService.KEY_MISSING, sport(report.sports(), "hockey").providerError());
	}

	@Test
	void statusIsAskedAtMostOncePerMinutePerSport() throws Exception {
		when(mongo.find(any(Query.class), eq(ApiRequestUsage.class))).thenReturn(List.of());
		for (String id : List.of("football", "basketball", "hockey")) {
			status(id, "{\"errors\":[],\"response\":{\"requests\":{\"current\":1,\"limit_day\":100}}}");
		}
		service.report();
		service.report();
		verify(client, times(1)).status("football");
	}
}
