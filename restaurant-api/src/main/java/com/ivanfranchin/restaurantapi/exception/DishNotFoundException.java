package com.ivanfranchin.restaurantapi.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class DishNotFoundException extends RuntimeException {

  public DishNotFoundException(UUID dishId) {
    super(String.format("Dish id '%s' not found", dishId));
  }
}
