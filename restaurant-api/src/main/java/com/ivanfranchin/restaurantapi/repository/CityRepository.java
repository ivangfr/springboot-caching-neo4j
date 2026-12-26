package com.ivanfranchin.restaurantapi.repository;

import com.ivanfranchin.restaurantapi.model.City;
import java.util.UUID;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CityRepository extends Neo4jRepository<City, UUID> {}
