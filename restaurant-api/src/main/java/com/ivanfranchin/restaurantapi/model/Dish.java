package com.ivanfranchin.restaurantapi.model;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Data
@NoArgsConstructor
@Node
public class Dish {

  @Id @GeneratedValue private UUID id;

  private String name;
  private BigDecimal price;

  public Dish(String name, BigDecimal price) {
    this.name = name;
    this.price = price;
  }
}
