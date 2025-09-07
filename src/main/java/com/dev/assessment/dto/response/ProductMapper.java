package com.dev.assessment.dto.response;

import com.dev.assessment.dto.request.ProductCreateRequest;
import com.dev.assessment.model.Product;

public final class ProductMapper {
  private ProductMapper() {}

  public static Product toEntity(ProductCreateRequest req) {
    if (req == null) return null;
    return Product.builder()
        .name(req.getName().trim())
        .quantity(req.getQuantity())
        .price(req.getPrice())
        .build();
  }

  public static ProductResponse toResponse(Product p) {
    if (p == null) return null;
    return ProductResponse.builder()
        .id(p.getId())
        .name(p.getName())
        .quantity(p.getQuantity())
        .price(p.getPrice())
        .build();
  }
}