package com.dev.assessment.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductCreateRequest {

  @NotBlank
  @Size(max = 255)
  private String name;

  @NotNull
  @Min(0)
  private Integer quantity;

  @NotNull
  @DecimalMin(value = "0.0", inclusive = true)
  private BigDecimal price;
}