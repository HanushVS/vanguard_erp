package com.vanguard.erp.controller;

import com.vanguard.erp.dto.ProductRequest;
import com.vanguard.erp.model.Product;
import com.vanguard.erp.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // Accessible to ANY authenticated user (USER or ADMIN)
    @GetMapping("/api/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // Accessible ONLY to ADMIN role
    @PostMapping("/api/admin/products")
    public ResponseEntity<Product> createProduct(@RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.createProduct(request));
    }
}
