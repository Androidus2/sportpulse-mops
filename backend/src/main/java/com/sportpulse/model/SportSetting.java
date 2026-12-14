package com.sportpulse.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** One document per sport; a sport without a document is enabled. */
@Document(collection = "sport_settings")
public record SportSetting(@Id String id, boolean enabled, Instant updatedAt) {
}
