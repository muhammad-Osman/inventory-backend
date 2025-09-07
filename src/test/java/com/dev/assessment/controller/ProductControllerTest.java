package com.dev.assessment.controller;

import com.dev.assessment.dto.request.ProductCreateRequest;
import com.dev.assessment.dto.response.InventorySummaryResponse;
import com.dev.assessment.dto.response.ProductResponse;
import com.dev.assessment.exception.NotFoundException;
import com.dev.assessment.service.ProductService;
import com.dev.assessment.utility.Utility;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProductService productService;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    Utility utility;

    @Test
    void update_quantity_notFound_returns_404() throws Exception {
        long id = 999L;
        int newQty = 5;

        when(productService.updateQuantity(id, newQty))
                .thenThrow(new NotFoundException("Product not found: " + id));

        String body = """
                {"quantity": %d}
                """.formatted(newQty);

        mockMvc.perform(put("/v1/products/" + id + "/quantity")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(body)
                )
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Product not found")))
                .andExpect(jsonPath("$.path").value(org.hamcrest.Matchers.endsWith("/v1/products/" + id + "/quantity")));
    }

    @Test
    void list_all_products_returns_200_and_json_array() throws Exception {
        var p1 = ProductResponse.builder().id(1L).name("Laptop").quantity(10).price(new BigDecimal("1299.99")).build();
        var p2 = ProductResponse.builder().id(2L).name("Mouse").quantity(0).price(new BigDecimal("19.99")).build();

        when(productService.findAll()).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/v1/products/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].quantity").value(0));
    }

    @Test
    void create_product_returns_201_and_body() throws Exception {
        var req = new ProductCreateRequest();
        req.setName("Laptop Stand");
        req.setQuantity(7);
        req.setPrice(new java.math.BigDecimal("29.99"));

        var resp = ProductResponse.builder()
                .id(100L).name("Laptop Stand").quantity(7).price(new java.math.BigDecimal("29.99"))
                .build();

        when(productService.create(any(ProductCreateRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/v1/products/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req))
                )
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/products/100")))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.name").value("Laptop Stand"))
                .andExpect(jsonPath("$.quantity").value(7))
                .andExpect(jsonPath("$.price").value(29.99));
    }

    @Test
    void create_product_validation_error_returns_400() throws Exception {
        var badJson = """
                      {"name":"", "quantity":-5, "price": 10.00}
                """;

        mockMvc.perform(post("/v1/products/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest())
                // from GlobalExceptionHandler -> ErrorResponse
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.quantity").exists());
    }

    @Test
    void update_quantity_success_returns_200_and_body() throws Exception {
        long id = 10L;
        int newQty = 42;

        var resp = ProductResponse.builder().id(id).name("Laptop").quantity(newQty).price(new BigDecimal("1299.99"))
                .build();

        when(productService.updateQuantity(id, newQty)).thenReturn(resp);

        String body = """
                {"quantity": %d}
                """.formatted(newQty);

        mockMvc.perform(put("/v1/products/" + id + "/quantity")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON).content(body)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.quantity").value(newQty))
                .andExpect(jsonPath("$.price").value(1299.99));
    }

    @Test
    void delete_success_returns_204() throws Exception {
        long id = 7L;

        doNothing().when(productService).delete(id);

        mockMvc.perform(delete("/v1/products/" + id))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_notFound_returns_404() throws Exception {
        long id = 999L;

        doThrow(new NotFoundException("Product not found: " + id))
                .when(productService).delete(id);

        mockMvc.perform(delete("/v1/products/" + id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Product not found")))
                .andExpect(jsonPath("$.path").value(org.hamcrest.Matchers.endsWith("/products/" + id)));
    }

    @Test
    void summary_success_returns_200_and_payload() throws Exception {
        var out = List.of(
                InventorySummaryResponse.OutOfStockItem.builder().id(2L).name("Mouse").build()
        );

        var sum = InventorySummaryResponse.builder()
                .totalProducts(2)
                .totalQuantity(10)
                .averagePrice(new BigDecimal("659.99"))
                .outOfStock(out)
                .build();

        when(productService.getSummary()).thenReturn(sum);

        mockMvc.perform(get("/v1/products/summary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalProducts").value(2))
                .andExpect(jsonPath("$.totalQuantity").value(10))
                .andExpect(jsonPath("$.averagePrice").value(659.99))
                .andExpect(jsonPath("$.outOfStock[0].id").value(2))
                .andExpect(jsonPath("$.outOfStock[0].name").value("Mouse"));
    }

}