package com.sportpulse.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.sportpulse.model.CachedProviderResponse;

public interface CachedProviderResponseRepository extends MongoRepository<CachedProviderResponse, String> {
}
