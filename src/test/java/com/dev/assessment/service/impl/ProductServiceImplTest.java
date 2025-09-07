package com.dev.assessment.service.impl;

import com.dev.assessment.dto.request.ProductCreateRequest;
import com.dev.assessment.exception.NotFoundException;
import com.dev.assessment.model.Product;
import com.dev.assessment.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class ProductServiceImplTest {
    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductServiceImpl service;

    @Test
    void getSummary_computes_totals_avg_and_outOfStock() {
        var p1 = Product.builder().id(1L).name("Laptop").quantity(10).price(new BigDecimal("1299.99")).build();
        var p2 = Product.builder().id(2L).name("Mouse").quantity(0).price(new BigDecimal("19.99")).build();

        when(productRepository.findAll()).thenReturn(List.of(p1, p2));
        when(productRepository.findByQuantityEquals(0)).thenReturn(List.of(p2));

        var summary = service.getSummary();

        assertThat(summary.getTotalProducts()).isEqualTo(2);
        assertThat(summary.getTotalQuantity()).isEqualTo(10);
        assertThat(summary.getAveragePrice()).isEqualByComparingTo(new BigDecimal("659.99"));
        assertThat(summary.getOutOfStock()).hasSize(1);
        assertThat(summary.getOutOfStock().get(0).getId()).isEqualTo(2L);
        assertThat(summary.getOutOfStock().get(0).getName()).isEqualTo("Mouse");

        verify(productRepository).findAll();
        verify(productRepository).findByQuantityEquals(0);
    }

    @Test
    void create_saves_entity_and_returns_dto() {
        var req = new ProductCreateRequest();
        req.setName("Laptop Stand");
        req.setQuantity(7);
        req.setPrice(new BigDecimal("29.99"));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product p = invocation.getArgument(0);
                    return Product.builder()
                            .id(100L)
                            .name(p.getName())
                            .quantity(p.getQuantity())
                            .price(p.getPrice())
                            .build();
                });

        var resp = service.create(req);

        verify(productRepository).save(captor.capture());
        Product toSave = captor.getValue();
        assertThat(toSave.getId()).isNull();
        assertThat(toSave.getName()).isEqualTo("Laptop Stand");
        assertThat(toSave.getQuantity()).isEqualTo(7);
        assertThat(toSave.getPrice()).isEqualByComparingTo("29.99");

        assertThat(resp.getId()).isEqualTo(100L);
        assertThat(resp.getName()).isEqualTo("Laptop Stand");
        assertThat(resp.getQuantity()).isEqualTo(7);
        assertThat(resp.getPrice()).isEqualByComparingTo("29.99");
    }

    @Test
    void updateQuantity_negative_throws() {
        assertThatThrownBy(() -> service.updateQuantity(1L, -1)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be >= 0");
        verifyNoInteractions(productRepository);
    }

    @Test
    void updateQuantity_happyPath_updates_and_saves() {
        var existing = Product.builder().id(10L).name("Laptop").quantity(5)
                .price(new BigDecimal("1299.99")).build();

        when(productRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        var resp = service.updateQuantity(10L, 42);

        assertThat(resp.getQuantity()).isEqualTo(42);
        verify(productRepository).findById(10L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateQuantity_notFound_throws404() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateQuantity(999L, 1))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    void delete_happyPath_deletes() {
        when(productRepository.existsById(5L)).thenReturn(true);

        service.delete(5L);

        verify(productRepository).existsById(5L);
        verify(productRepository).deleteById(5L);
    }

    @Test
    void delete_notFound_throws404() {
        when(productRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L)).isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Product not found");

        verify(productRepository).existsById(999L);
        verify(productRepository, never()).deleteById(anyLong());
    }

}
