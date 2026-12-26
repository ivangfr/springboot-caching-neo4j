package com.ivanfranchin.restaurantapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.restaurantapi.model.City;
import com.ivanfranchin.restaurantapi.repository.CityRepository;
import com.ivanfranchin.restaurantapi.rest.dto.CityResponse;
import com.ivanfranchin.restaurantapi.rest.dto.CreateCityRequest;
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
class CityIT {

  @Autowired private RestTestClient restTestClient;

  @Autowired private CityRepository cityRepository;

  @BeforeEach
  void setUp() {
    cityRepository.deleteAll();
  }

  @Test
  void testGetCity() {
    City city = saveCity("Porto");

    String url = String.format(API_CITIES_CITY_ID_URL, city.getId());
    CityResponse cityResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(CityResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(cityResponse).isNotNull();
    assertThat(cityResponse.id()).isNotNull();
    assertThat(cityResponse.name()).isEqualTo(city.getName());
    assertThat(cityResponse.restaurants().size()).isEqualTo(0);
  }

  @Test
  void testGetCities() {
    ParameterizedTypeReference<RestResponsePageImpl<City>> responseType =
        new ParameterizedTypeReference<>() {};
    RestResponsePageImpl<City> page =
        restTestClient
            .get()
            .uri(API_CITIES_URL)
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
  void testCreateCity() {
    CreateCityRequest createCityRequest = new CreateCityRequest("Porto");

    CityResponse cityResponse =
        restTestClient
            .post()
            .uri(API_CITIES_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createCityRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(CityResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(cityResponse).isNotNull();
    assertThat(cityResponse.id()).isNotNull();
    assertThat(cityResponse.name()).isEqualTo(createCityRequest.name());
    assertThat(cityResponse.restaurants().size()).isEqualTo(0);

    Optional<City> optionalCity = cityRepository.findById(cityResponse.id());
    assertThat(optionalCity.isPresent()).isTrue();
  }

  @Test
  void testDeleteCity() {
    City city = saveCity("Porto");

    String url = String.format(API_CITIES_CITY_ID_URL, city.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<City> optionalCity = cityRepository.findById(city.getId());
    assertThat(optionalCity.isPresent()).isFalse();
  }

  private City saveCity(String name) {
    return cityRepository.save(new City(name));
  }

  private static final String API_CITIES_URL = "/api/cities";
  private static final String API_CITIES_CITY_ID_URL = "/api/cities/%s";
}
