package com.dev.assessment.repository;

import com.dev.assessment.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
  List<Product> findByNameContainingIgnoreCase(String name);
  List<Product> findByQuantityEquals(Integer quantity);
}