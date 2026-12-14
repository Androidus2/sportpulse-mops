package com.sportpulse.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.sportpulse.model.CachedTeam;

public interface CachedTeamRepository extends MongoRepository<CachedTeam, String> {
}
