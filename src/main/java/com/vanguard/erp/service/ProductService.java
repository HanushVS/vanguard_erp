package com.vanguard.erp.service;

import com.vanguard.erp.dto.ProductRequest;
import com.vanguard.erp.model.Inventory;
import com.vanguard.erp.model.Product;
import com.vanguard.erp.repository.InventoryRepository;
import com.vanguard.erp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        if (productRepository.findBySku(request.getSku()).isPresent()) {
            throw new IllegalArgumentException("Product with SKU " + request.getSku() + " already exists.");
        }

        Product product = Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .build();
        
        Product savedProduct = productRepository.save(product);

        // Automatically initialize inventory to 0 when a new product is created
        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .quantity(0)
                .build();
        inventoryRepository.save(inventory);

        return savedProduct;
    }
}
