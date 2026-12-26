# springboot-caching-neo4j

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-ivan.franchin-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/ivan.franchin)

The goal of this project is to explore how caching works. For it, we are going to implement a simple [`Spring Boot`](https://docs.spring.io/spring-boot/index.html) application called `restaurant-api`. We are using [`Neo4j`](https://neo4j.com) for storage and, for caching, we can pick one of the following providers: [`Simple`](https://docs.spring.io/spring-boot/reference/io/caching.html#io.caching.provider.simple), [`Caffeine`](https://github.com/ben-manes/caffeine) or [`Redis`](https://redis.io/).

## Proof-of-Concepts & Articles

On [ivangfr.github.io](https://ivangfr.github.io), I have compiled my Proof-of-Concepts (PoCs) and articles. You can easily search for the technology you are interested in by using the filter. Who knows, perhaps I have already implemented a PoC or written an article about what you are looking for.

## Additional Readings

- [**Medium**] [**Implementing Cache using Caffeine in a Spring Boot API that uses Spring Data JPA and PostgreSQL**](https://medium.com/@ivangfr/implementing-cache-using-caffeine-in-a-spring-boot-api-that-uses-spring-data-jpa-and-postgresql-3220cabacdc7)
- [**Medium**] [**Implementing Cache using Redis in a Spring Boot API that uses Spring Data JPA and PostgreSQL**](https://medium.com/@ivangfr/implementing-cache-using-redis-in-a-spring-boot-api-that-uses-spring-data-jpa-and-postgresql-1abc4493bfa2)

## Project Overview

```mermaid
flowchart LR
    subgraph users ["Users"]
        HTTP["REST Clients"]
        Browser["Browser"]
    end

    subgraph restaurant-api ["restaurant-api:8080\n(Spring Boot)"]
        RestCtrl["CityController\nRestaurantController\nRestaurantDishController\n/api"]
        SwaggerUI["Swagger UI"]
        Cache["Cache Manager\n(spring.profiles.active)"]
        InMemCache[("In-Memory Cache\nCITIES, RESTAURANTS, DISHES")]
    end

    subgraph redis ["Redis"]
        RedisCache[("redis:6379\nCITIES, RESTAURANTS, DISHES")]
        RedisUI["redis-commander:8081"]
    end

    subgraph neo4j ["Neo4j"]
        db[("neo4j:7687\ncities, restaurants, dishes")]
        Neo4jUI["Neo4j Browser:7474"]
    end

    HTTP -->|"calls"| RestCtrl
    Browser -->|"accesses"| SwaggerUI
    SwaggerUI -->|"uses"| RestCtrl
    RestCtrl -->|"reads/writes\n(cache-aside)"| Cache
    Cache -.->|"default | caffeine profile\n(in-process)"| InMemCache
    Cache -.->|"redis profile\n(distributed)"| RedisCache
    RestCtrl -->|"queries on cache miss"| db
    Browser -->|"manages"| RedisUI
    RedisUI -->|"monitors"| RedisCache
    Browser -->|"manages"| Neo4jUI
    Neo4jUI -->|"queries"| db
```

## Applications

- **restaurant-api**

  `Spring Boot` Web Java application that has endpoints to manage restaurants, cities (where the restaurants are located in) and dishes that restaurants have. Data is stored in `Neo4j` and caching handled by `Caffeine` or `Redis`.

  ![restaurant-api-swagger](documentation/restaurant-api-swagger.png)

## Caching

The application uses 3 caches: `CITIES`, `RESTAURANTS` and `DISHES`.

Caching is applied at controller level. For instance, if you call `GET /api/restaurants/123` for the first time, the application will check whether the key `123` is present in the `RESTAURANTS` cache; if not, it must go to DB to get the information about the restaurant (payload). Let's say that the payload is:

```
{ "name": "Happy Pizza", "city": {"id": 1, "name": "Berlin"}, "dishes": [] }
```

Before the endpoint finishes and returns the result, the key and its payload are saved in `RESTAURANTS` cache:

```
{ "123" = {"name": "Happy Pizza", "city": {"id": 1, "name": "Berlin"}, "dishes": []} }
```

On subsequent calls to `GET /api/restaurants/123` (and as far as the data is not evicted), the application just needs to go to the cache and get the value.

By the way, we have implemented more advanced caching logic than the one presented above. For example, imagine that you have a city cached in the `CITIES` cache and a new restaurant is created in that city. In this case, the cache of the city is evicted from `CITIES` (because the list of restaurants in the city changed) and a new cache for the restaurant is put in the `RESTAURANTS` cache. The same happens when a restaurant is deleted/updated or a restaurant dish is added/deleted/updated.

## Prerequisites

- [`Java 25`](https://www.oracle.com/java/technologies/downloads/#java25) or higher
- A containerization tool (e.g., [`Docker`](https://www.docker.com), [`Podman`](https://podman.io), etc.)
- [`jq`](https://jqlang.github.io/jq/)

## Start Environment

Open a terminal and, inside the `springboot-caching-neo4j` root folder, run:

```bash
docker compose up -d
```

## Running restaurant-api using Maven

- In a terminal, make sure you are inside the `springboot-caching-neo4j` root folder;

- Start the application by picking one of the following cache providers:
  - `Simple` cache provider
    ```bash
    ./mvnw clean spring-boot:run --projects restaurant-api
    ```
  - `Caffeine` cache provider
    ```bash
    ./mvnw clean spring-boot:run --projects restaurant-api -Dspring-boot.run.profiles=caffeine
    ```
  - `Redis` cache provider
    ```bash
    ./mvnw clean spring-boot:run --projects restaurant-api -Dspring-boot.run.profiles=redis
    ```

## Running the application as a Docker container

- Build Docker Image

  In a terminal, make sure you are in the `springboot-caching-neo4j` root folder;

  - JVM
    ```bash
    ./build-docker-images.sh
    ```
  - Native
    ```bash
    ./build-docker-images native
    ```

- Environment Variables

  | Environment Variable | Description |
  |---|---|
  | `SPRING_PROFILES_ACTIVE` | Specify the type of profile to run the application. To use `Redis` provider for caching set `redis`. To use `Caffeine` for caching set `caffeine`. The default profile will use `Simple` caching. |
  | `NEO4J_HOST` | Specify host of the `Neo4j` to use (default `localhost`) |
  | `NEO4J_PORT` | Specify port of the `Neo4j` to use (default `7687`) |
  | `REDIS_HOST` | Specify host of the `Redis` to use (default `localhost`) |
  | `REDIS_PORT` | Specify port of the `Redis` to use (default `6379`) |

- Run Docker Container (for instance, using `redis` profile)

  ```bash
  docker run --rm --name restaurant-api \
    -p 8080:8080 \
    -e SPRING_PROFILES_ACTIVE=redis \
    -e NEO4J_HOST=neo4j \
    -e REDIS_HOST=redis \
    --network=springboot-caching-neo4j_default \
    ivanfranchin/restaurant-api:1.0.0
  ```

## Application URLs

| Application | URL |
|---|---|
| restaurant-api | http://localhost:8080/swagger-ui.html |

## Simulation

Open a terminal and run the following commands:

- Create a city

  ```bash
  CITY_ID=$(curl -s -X POST http://localhost:8080/api/cities -H  "Content-Type: application/json" -d '{"name":"Berlin"}' | jq -r .id)

  curl -i http://localhost:8080/api/cities/$CITY_ID
  ```

- Create a restaurant in the city

  ```bash
  RESTAURANT_ID=$(curl -s -X POST http://localhost:8080/api/restaurants -H  "Content-Type: application/json" -d '{"cityId":"'$CITY_ID'", "name":"Happy Burger"}' | jq -r .id)

  curl -i http://localhost:8080/api/restaurants/$RESTAURANT_ID
  ```

- Create a dish for the restaurant

  ```bash
  DISH_ID=$(curl -s -X POST http://localhost:8080/api/restaurants/$RESTAURANT_ID/dishes -H  "Content-Type: application/json" -d '{"name":"Cheese Burger", "price":9.99}' | jq -r .id)

  curl -i http://localhost:8080/api/restaurants/$RESTAURANT_ID/dishes/$DISH_ID
  ```

## Checking Caching Statistics

Caching statistics can be obtained by calling `/actuator/prometheus` endpoint:

```bash
curl -s http://localhost:8080/actuator/prometheus | grep cacheManager
```

## Useful Links

- **Neo4j**

  `Neo4j` UI can be accessed at http://localhost:7474/browser

  No authentication is needed, just click `Connect` button

- **redis-commander**

  `redis-commander` UI can be accessed at http://localhost:8081

## Shutdown

- To stop `restaurant-api` application, go to the terminal where it is running and press `Ctrl+C`;
- To stop and remove Compose containers, network, and volumes, go to a terminal and inside the `springboot-caching-neo4j` root folder, run the following command:
  ```bash
  docker compose down -v
  ```

## Running Tests

- In a terminal, make sure you are inside the `springboot-caching-neo4j` root folder;

- Start the tests by picking one of the following cache providers:
  - `Simple` cache provider
    ```bash
    ./mvnw clean verify --projects restaurant-api
    ```
  - `Caffeine` cache provider
    ```bash
    ./mvnw clean verify --projects restaurant-api -DargLine="-Dspring.profiles.active=caffeine"
    ```
  - `Redis` cache provider
    ```bash
    ./mvnw clean verify --projects restaurant-api -DargLine="-Dspring.profiles.active=redis"
    ```

## Code Formatting

- To check that the source code follows the formatting rules, run:

  ```bash
  ./mvnw spotless:check
  ```

- To fix formatting violations, run:

  ```bash
  ./mvnw spotless:apply
  ```

## Cleanup

To remove the Docker image created by this project, go to a terminal and, inside the `springboot-caching-neo4j` root folder, run the following script:

```bash
./remove-docker-images.sh
```

## How to optimize PNG screenshots in documentation folder

\[**Medium**\]: [**How I Reduce GIF and Screenshot Sizes for My Technical Articles on macOS**](https://medium.com/itnext/how-i-reduce-gif-and-screenshot-sizes-for-my-technical-articles-on-macos-7fea331afc68)

## Support

If you find this useful, consider buying me a coffee:

<a href="https://buymeacoffee.com/ivan.franchin"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50"></a>

## License

This project is licensed under the [MIT License](./LICENSE).

## References

- https://docs.spring.io/spring-boot/reference/io/caching.html#io.caching
- https://github.com/spring-projects/spring-data-neo4j
- https://docs.spring.io/spring-data/neo4j/reference/
