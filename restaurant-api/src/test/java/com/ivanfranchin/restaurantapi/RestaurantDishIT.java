package com.ivanfranchin.restaurantapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.restaurantapi.model.City;
import com.ivanfranchin.restaurantapi.model.Dish;
import com.ivanfranchin.restaurantapi.model.Restaurant;
import com.ivanfranchin.restaurantapi.repository.CityRepository;
import com.ivanfranchin.restaurantapi.repository.DishRepository;
import com.ivanfranchin.restaurantapi.repository.RestaurantRepository;
import com.ivanfranchin.restaurantapi.rest.dto.CreateDishRequest;
import com.ivanfranchin.restaurantapi.rest.dto.DishResponse;
import com.ivanfranchin.restaurantapi.rest.dto.RestaurantMenu;
import com.ivanfranchin.restaurantapi.rest.dto.UpdateDishRequest;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ImportTestcontainers(MyContainers.class)
class RestaurantDishIT {

  @Autowired private RestTestClient restTestClient;

  @Autowired private CityRepository cityRepository;

  @Autowired private DishRepository dishRepository;

  @Autowired private RestaurantRepository restaurantRepository;

  @BeforeEach
  void setUp() {
    dishRepository.deleteAll();
    restaurantRepository.deleteAll();
    cityRepository.deleteAll();
  }

  @Test
  void testGetRestaurantDish() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);
    Dish dish = saveDish(restaurant);

    String url =
        String.format(
            API_RESTAURANTS_RESTAURANT_ID_DISHES_DISH_ID_URL, restaurant.getId(), dish.getId());
    DishResponse dishResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(DishResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(dishResponse).isNotNull();
    assertThat(dishResponse.id()).isEqualTo(dish.getId());
    assertThat(dishResponse.name()).isEqualTo(dish.getName());
    assertThat(dishResponse.price()).isEqualTo(dish.getPrice());
  }

  @Test
  void testGetRestaurantDishes() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);
    Dish dish = saveDish(restaurant);

    String url = String.format(API_RESTAURANTS_RESTAURANT_ID_DISHES_URL, restaurant.getId());
    RestaurantMenu restaurantMenu =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(RestaurantMenu.class)
            .returnResult()
            .getResponseBody();

    assertThat(restaurantMenu).isNotNull();
    assertThat(restaurantMenu.dishes().size()).isEqualTo(1);
    assertThat(restaurantMenu.dishes().getFirst().id()).isEqualTo(dish.getId());
    assertThat(restaurantMenu.dishes().getFirst().name()).isEqualTo(dish.getName());
    assertThat(restaurantMenu.dishes().getFirst().price()).isEqualTo(dish.getPrice());
  }

  @Test
  void testCreateRestaurantDish() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);

    CreateDishRequest createDishRequest =
        new CreateDishRequest("Pizza Salami", BigDecimal.valueOf(7.5));

    String url = String.format(API_RESTAURANTS_RESTAURANT_ID_DISHES_URL, restaurant.getId());
    DishResponse dishResponse =
        restTestClient
            .post()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createDishRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(DishResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(dishResponse).isNotNull();
    assertThat(dishResponse.id()).isNotNull();
    assertThat(dishResponse.name()).isEqualTo(createDishRequest.name());
    assertThat(dishResponse.price()).isEqualTo(createDishRequest.price());

    Optional<Restaurant> optionalRestaurant = restaurantRepository.findById(restaurant.getId());
    assertThat(optionalRestaurant.isPresent()).isTrue();
    optionalRestaurant.ifPresent(r -> {
      assertThat(r.getDishes().size()).isEqualTo(1);
      assertThat(r.getCity()).isNotNull();
    });
  }

  @Test
  void testUpdateRestaurantDish() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);
    Dish dish = saveDish(restaurant);

    UpdateDishRequest updateDishRequest =
        new UpdateDishRequest("Pizza Tuna", BigDecimal.valueOf(8.5));

    String url =
        String.format(
            API_RESTAURANTS_RESTAURANT_ID_DISHES_DISH_ID_URL, restaurant.getId(), dish.getId());
    DishResponse dishResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateDishRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(DishResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(dishResponse).isNotNull();
    assertThat(dishResponse.id()).isEqualTo(dish.getId());
    assertThat(dishResponse.name()).isEqualTo(updateDishRequest.name());
    assertThat(dishResponse.price()).isEqualTo(updateDishRequest.price());

    Optional<Restaurant> optionalRestaurant = restaurantRepository.findById(restaurant.getId());
    assertThat(optionalRestaurant.isPresent()).isTrue();
    optionalRestaurant.ifPresent(r -> {
      assertThat(r.getDishes().size()).isEqualTo(1);
      assertThat(r.getCity()).isNotNull();
      assertThat(r.getCity().getRestaurants().size()).isEqualTo(1);
    });
  }

  @Test
  void testDeleteRestaurantDish() {
    City city = saveCity("Porto");
    Restaurant restaurant = saveRestaurant(city);
    Dish dish = saveDish(restaurant);

    String url =
        String.format(
            API_RESTAURANTS_RESTAURANT_ID_DISHES_DISH_ID_URL, restaurant.getId(), dish.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Restaurant> optionalRestaurant = restaurantRepository.findById(restaurant.getId());
    assertThat(optionalRestaurant.isPresent()).isTrue();
    optionalRestaurant.ifPresent(r -> {
      assertThat(r.getDishes().size()).isEqualTo(0);
      assertThat(r.getCity()).isNotNull();
      assertThat(r.getCity().getRestaurants().size()).isEqualTo(1);
    });
  }

  private Dish saveDish(Restaurant restaurant) {
    Dish dish = new Dish("Pizza Salami", BigDecimal.valueOf(7.5));
    dish = dishRepository.save(dish);
    restaurant.getDishes().add(dish);
    restaurantRepository.save(restaurant);
    return dish;
  }

  private Restaurant saveRestaurant(City city) {
    Restaurant restaurant = new Restaurant("Happy Pizza", city);
    city.getRestaurants().add(restaurant);
    cityRepository.save(city);
    return restaurantRepository.save(restaurant);
  }

  private City saveCity(String name) {
    return cityRepository.save(new City(name));
  }

  private static final String API_RESTAURANTS_RESTAURANT_ID_DISHES_URL =
      "/api/restaurants/%s/dishes";
  private static final String API_RESTAURANTS_RESTAURANT_ID_DISHES_DISH_ID_URL =
      "/api/restaurants/%s/dishes/%s";
}
