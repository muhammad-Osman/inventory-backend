package com.dev.assessment.service;

import com.dev.assessment.dto.request.ProductCreateRequest;
import com.dev.assessment.dto.response.InventorySummaryResponse;
import com.dev.assessment.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
    ProductResponse create(ProductCreateRequest request);
    List<ProductResponse> findAll();
    List<ProductResponse> searchByName(String name);
    ProductResponse updateQuantity(Long id, int quantity);
    void delete(Long id);
    public InventorySummaryResponse getSummary();
    public Page<ProductResponse> findAllPaged(Pageable pageable);
}