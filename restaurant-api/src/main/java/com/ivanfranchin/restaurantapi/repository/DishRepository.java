package com.ivanfranchin.restaurantapi.repository;

import com.ivanfranchin.restaurantapi.model.Dish;
import java.util.UUID;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DishRepository extends Neo4jRepository<Dish, UUID> {}
