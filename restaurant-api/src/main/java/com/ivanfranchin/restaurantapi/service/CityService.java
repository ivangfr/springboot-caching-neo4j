package com.ivanfranchin.restaurantapi.service;

import com.ivanfranchin.restaurantapi.exception.CityNotFoundException;
import com.ivanfranchin.restaurantapi.model.City;
import com.ivanfranchin.restaurantapi.repository.CityRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CityService {

  private final CityRepository cityRepository;

  public City saveCity(City city) {
    return cityRepository.save(city);
  }

  public Page<City> getCities(Pageable pageable) {
    return cityRepository.findAll(pageable);
  }

  public void deleteCity(City city) {
    cityRepository.delete(city);
  }

  public City validateAndGetCity(UUID cityId) {
    return cityRepository.findById(cityId).orElseThrow(() -> new CityNotFoundException(cityId));
  }
}
