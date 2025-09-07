package com.dev.assessment.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Builder
public class InventorySummaryResponse {
  long totalProducts;
  long totalQuantity;
  BigDecimal averagePrice;
  List<OutOfStockItem> outOfStock;

  @Value
  @Builder
  public static class OutOfStockItem {
    Long id;
    String name;
  }
}