package com.dev.assessment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI inventoryOpenAPI() {
    return new OpenAPI()
        .info(new Info()
            .title("Product Service")
            .description("REST API for managing products in an inventory system")
            .version("v1")
            .contact(new Contact().name("Muhammad Usman").email("muhammad.usman1282@outlook.com")));
  }

}