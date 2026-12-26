package com.ivanfranchin.restaurantapi.service;

import static com.ivanfranchin.restaurantapi.config.CachingConfig.CITIES;

import com.ivanfranchin.restaurantapi.exception.DishNotFoundException;
import com.ivanfranchin.restaurantapi.exception.RestaurantNotFoundException;
import com.ivanfranchin.restaurantapi.model.Dish;
import com.ivanfranchin.restaurantapi.model.Restaurant;
import com.ivanfranchin.restaurantapi.repository.DishRepository;
import com.ivanfranchin.restaurantapi.repository.RestaurantRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class RestaurantService {

  private final RestaurantRepository restaurantRepository;
  private final DishRepository dishRepository;
  private final CacheManager cacheManager;

  public Page<Restaurant> getRestaurants(Pageable pageable) {
    return restaurantRepository.findAll(pageable);
  }

  public Restaurant saveRestaurant(Restaurant restaurant) {
    return restaurantRepository.save(restaurant);
  }

  public void deleteRestaurant(Restaurant restaurant) {
    restaurant.getDishes().forEach(dishRepository::delete);
    restaurantRepository.delete(restaurant);
    evictCityCache(restaurant.getCity().getId());
  }

  public Restaurant validateAndGetRestaurant(UUID restaurantId) {
    return restaurantRepository
        .findById(restaurantId)
        .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));
  }

  public Dish validateAndGetDish(Restaurant restaurant, UUID dishId) {
    return restaurant.getDishes().stream()
        .filter(dish -> dish.getId().equals(dishId))
        .findFirst()
        .orElseThrow(() -> new DishNotFoundException(dishId));
  }

  private void evictCityCache(UUID cityId) {
    Cache cache = cacheManager.getCache(CITIES);
    if (cache != null) {
      cache.evictIfPresent(cityId);
    }
  }
}
