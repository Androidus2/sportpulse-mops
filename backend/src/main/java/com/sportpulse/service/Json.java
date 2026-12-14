package com.sportpulse.service;

import com.fasterxml.jackson.databind.JsonNode;

final class Json {

	private Json() {
	}

	static String text(JsonNode value) {
		return value != null && value.isValueNode() && !value.isNull() && !value.asText().isBlank()
				? value.asText().trim() : null;
	}

	static Integer number(JsonNode value) {
		if (value == null) return null;
		if (value.isIntegralNumber()) return value.intValue();
		if (value.isTextual() && value.asText().matches("\\d+")) return Integer.parseInt(value.asText());
		return null;
	}

	static Long id(JsonNode value) {
		return value != null && value.isIntegralNumber() && value.longValue() > 0 ? value.longValue() : null;
	}
}
