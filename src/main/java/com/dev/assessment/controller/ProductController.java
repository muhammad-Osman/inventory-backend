package com.dev.assessment.controller;

import com.dev.assessment.dto.request.ProductCreateRequest;
import com.dev.assessment.dto.request.ProductQuantityUpdateRequest;
import com.dev.assessment.dto.response.InventorySummaryResponse;
import com.dev.assessment.dto.response.ProductResponse;
import com.dev.assessment.service.ProductService;
import com.dev.assessment.utility.Utility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Products", description = "Product Management API")
@RestController
@RequestMapping("/v1/products")
@AllArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final Utility utility;

    @Operation(summary = "Create a new product")
    @PostMapping("/create")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductCreateRequest request) {
        ProductResponse created = productService.create(request);
        return ResponseEntity
                .created(URI.create("/products/" + created.getId()))
                .body(created);
    }

    @Operation(summary = "List all products")
    @GetMapping("/all")
    public List<ProductResponse> findAll() {
        return productService.findAll();
    }

    @Operation(summary = "List all products paginated")
    @GetMapping(params = {"page", "size"})
    public Page<ProductResponse> findAllPaged(@RequestParam int page, @RequestParam int size,
                                              @RequestParam(required = false) String sort) {
        Sort sortSpec = utility.parseSort(sort);
        var pageable = PageRequest.of(page, size, sortSpec);
        return productService.findAllPaged(pageable);
    }

    @Operation(summary = "Search products by name (case-insensitive)")
    @GetMapping("/search")
    public List<ProductResponse> search(@RequestParam(name = "name", required = false) String name) {
        return productService.searchByName(name);
    }

    @Operation(summary = "Update product quantity")
    @PutMapping("/{id}/quantity")
    public ProductResponse updateQuantity(@PathVariable Long id,
                                          @Valid @RequestBody ProductQuantityUpdateRequest request) {
        return productService.updateQuantity(id, request.getQuantity());
    }

    @Operation(summary = "Delete product by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get inventory summary (totals, averages, out-of-stock)")
    @GetMapping("/summary")
    public InventorySummaryResponse summary() {
        return productService.getSummary();
    }


}
