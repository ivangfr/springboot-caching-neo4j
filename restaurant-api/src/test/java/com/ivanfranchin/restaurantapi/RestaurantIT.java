package com.ivanfranchin.restaurantapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.restaurantapi.model.City;
import com.ivanfranchin.restaurantapi.model.Restaurant;
import com.ivanfranchin.restaurantapi.repository.CityRepository;
import com.ivanfranchin.restaurantapi.repository.RestaurantRepository;
import com.ivanfranchin.restaurantapi.rest.dto.CreateRestaurantRequest;
import com.ivanfranchin.restaurantapi.rest.dto.RestaurantResponse;
import com.ivanfranchin.restaurantapi.rest.dto.UpdateRestaurantRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ImportTestcontainers(MyContainers.class)
class RestaurantIT {

  @Autowired private RestTestClient restTestClient;

  @Autowired private CityRepository cityRepository;

  @Autowired private RestaurantRepository restaurantRepository;

  @BeforeEach
  void setUp() {
    restaurantRepository.deleteAll();
    cityRepository.deleteAll();
  }

  @Test
  void testGetRestaurant() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);

    String url = String.format(API_RESTAURANTS_RESTAURANT_ID_URL, restaurant.getId());
    RestaurantResponse restaurantResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(RestaurantResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(restaurantResponse).isNotNull();
    assertThat(restaurantResponse.id()).isEqualTo(restaurant.getId());
    assertThat(restaurantResponse.name()).isEqualTo(restaurant.getName());
    assertThat(restaurantResponse.city().id()).isEqualTo(restaurant.getCity().getId());
    assertThat(restaurantResponse.city().name()).isEqualTo(restaurant.getCity().getName());
    assertThat(restaurantResponse.dishes().size()).isEqualTo(0);
  }

  @Test
  void testGetRestaurants() {
    ParameterizedTypeReference<RestResponsePageImpl<Restaurant>> responseType =
        new ParameterizedTypeReference<>() {};
    RestResponsePageImpl<Restaurant> page =
        restTestClient
            .get()
            .uri(API_RESTAURANTS_URL)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(responseType)
            .returnResult()
            .getResponseBody();

    assertThat(page).isNotNull();
    assertThat(page.getTotalElements()).isEqualTo(0);
    assertThat(page.getContent().size()).isEqualTo(0);
  }

  @Test
  void testCreateRestaurant() {
    City city = saveCity("Porto");
    CreateRestaurantRequest createRestaurantRequest =
        new CreateRestaurantRequest(city.getId(), "Happy Pizza");

    RestaurantResponse restaurantResponse =
        restTestClient
            .post()
            .uri(API_RESTAURANTS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createRestaurantRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(RestaurantResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(restaurantResponse).isNotNull();
    assertThat(restaurantResponse.id()).isNotNull();
    assertThat(restaurantResponse.name()).isEqualTo(createRestaurantRequest.name());
    assertThat(restaurantResponse.city().id()).isEqualTo(createRestaurantRequest.cityId());
    assertThat(restaurantResponse.dishes().size()).isEqualTo(0);

    Optional<Restaurant> optionalRestaurant =
        restaurantRepository.findById(restaurantResponse.id());
    assertThat(optionalRestaurant.isPresent()).isTrue();
    optionalRestaurant.ifPresent(r -> assertThat(r.getCity()).isNotNull());

    Optional<City> optionalCity = cityRepository.findById(city.getId());
    assertThat(optionalCity.isPresent()).isTrue();
    optionalCity.ifPresent(c -> assertThat(c.getRestaurants().size()).isEqualTo(1));
  }

  @Test
  void testUpdateRestaurant() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);

    City city2 = saveCity("Berlin");
    UpdateRestaurantRequest updateRestaurantRequest =
        new UpdateRestaurantRequest(city2.getId(), "Happy Burger");

    String url = String.format(API_RESTAURANTS_RESTAURANT_ID_URL, restaurant.getId());
    RestaurantResponse restaurantResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateRestaurantRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(RestaurantResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(restaurantResponse).isNotNull();
    assertThat(restaurantResponse.id()).isEqualTo(restaurant.getId());
    assertThat(restaurantResponse.name()).isEqualTo(updateRestaurantRequest.name());
    assertThat(restaurantResponse.city().id()).isEqualTo(updateRestaurantRequest.cityId());
    assertThat(restaurantResponse.dishes().size()).isEqualTo(0);

    Optional<Restaurant> optionalRestaurant = restaurantRepository.findById(restaurant.getId());
    assertThat(optionalRestaurant.isPresent()).isTrue();
    optionalRestaurant.ifPresent(r -> assertThat(r.getCity()).isNotNull());

    Optional<City> optionalCity = cityRepository.findById(city.getId());
    assertThat(optionalCity.isPresent()).isTrue();
    optionalCity.ifPresent(c -> assertThat(c.getRestaurants().size()).isEqualTo(0));

    Optional<City> optionalCity2 = cityRepository.findById(city2.getId());
    assertThat(optionalCity2.isPresent()).isTrue();
    optionalCity2.ifPresent(c -> assertThat(c.getRestaurants().size()).isEqualTo(1));
  }

  @Test
  void testDeleteRestaurant() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);

    String url = String.format(API_RESTAURANTS_RESTAURANT_ID_URL, restaurant.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Restaurant> optionalRestaurant = restaurantRepository.findById(restaurant.getId());
    assertThat(optionalRestaurant.isPresent()).isFalse();

    Optional<City> optionalCity = cityRepository.findById(city.getId());
    assertThat(optionalCity.isPresent()).isTrue();
    optionalCity.ifPresent(c -> assertThat(c.getRestaurants().size()).isEqualTo(0));
  }

  private City saveCity(String name) {
    return cityRepository.save(new City(name));
  }

  private Restaurant saveRestaurant(City city) {
    Restaurant restaurant = new Restaurant("Happy Pizza", city);
    city.getRestaurants().add(restaurant);
    cityRepository.save(city);
    return restaurantRepository.save(restaurant);
  }

  private static final String API_RESTAURANTS_URL = "/api/restaurants";
  private static final String API_RESTAURANTS_RESTAURANT_ID_URL = "/api/restaurants/%s";
}
