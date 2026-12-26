package com.ivanfranchin.restaurantapi.service;

import com.ivanfranchin.restaurantapi.model.Dish;
import com.ivanfranchin.restaurantapi.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class DishService {

  private final DishRepository dishRepository;

  public Dish saveDish(Dish dish) {
    return dishRepository.save(dish);
  }

  public void deleteDish(Dish dish) {
    dishRepository.delete(dish);
  }
}
