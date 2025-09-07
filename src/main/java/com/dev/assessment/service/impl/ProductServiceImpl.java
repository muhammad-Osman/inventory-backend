package com.dev.assessment.service.impl;

import com.dev.assessment.dto.request.ProductCreateRequest;
import com.dev.assessment.dto.response.InventorySummaryResponse;
import com.dev.assessment.dto.response.ProductMapper;
import com.dev.assessment.dto.response.ProductResponse;
import com.dev.assessment.exception.NotFoundException;
import com.dev.assessment.model.Product;
import com.dev.assessment.repository.ProductRepository;
import com.dev.assessment.service.ProductService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    @Override
    public ProductResponse create(ProductCreateRequest request) {
        Product entity = ProductMapper.toEntity(request);
        Product saved = productRepository.save(entity);
        return ProductMapper.toResponse(saved);
    }

    @Override
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(ProductMapper::toResponse).toList();
    }

    @Override
    public List<ProductResponse> searchByName(String name) {
        if (!StringUtils.hasText(name)) {
            return findAll();
        }
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Override
    public ProductResponse updateQuantity(Long id, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must be >= 0");
        }
        var p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
        p.setQuantity(quantity);
        return ProductMapper.toResponse(productRepository.save(p));
    }

    @Override
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new NotFoundException("Product not found: " + id);
        }
        productRepository.deleteById(id);
    }

    @Override
    public InventorySummaryResponse getSummary() {
        var all = productRepository.findAll();
        long totalProducts = all.size();
        long totalQuantity = all.stream().mapToLong(p -> p.getQuantity() == null ? 0 : p.getQuantity()).sum();

        BigDecimal avg = BigDecimal.ZERO;
        if (!all.isEmpty()) {
            BigDecimal sum = all.stream()
                    .map(p -> p.getPrice() == null ? BigDecimal.ZERO : p.getPrice())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            avg = sum.divide(BigDecimal.valueOf(all.size()), 2, RoundingMode.HALF_UP);
        }

        var outOfStock = productRepository.findByQuantityEquals(0).stream()
                .map(p -> InventorySummaryResponse.OutOfStockItem.builder()
                        .id(p.getId()).name(p.getName()).build())
                .toList();

        return InventorySummaryResponse.builder()
                .totalProducts(totalProducts)
                .totalQuantity(totalQuantity)
                .averagePrice(avg)
                .outOfStock(outOfStock)
                .build();
    }

    @Override
    public Page<ProductResponse> findAllPaged(Pageable pageable) {
        return productRepository.findAll(pageable).map(ProductMapper::toResponse);
    }

}