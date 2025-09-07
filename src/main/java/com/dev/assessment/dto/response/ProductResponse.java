package com.dev.assessment.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class ProductResponse {
  Long id;
  String name;
  Integer quantity;
  BigDecimal price;
}