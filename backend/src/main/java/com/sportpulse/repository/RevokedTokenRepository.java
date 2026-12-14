package com.sportpulse.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.sportpulse.model.RevokedToken;

public interface RevokedTokenRepository extends MongoRepository<RevokedToken, String> {
}
