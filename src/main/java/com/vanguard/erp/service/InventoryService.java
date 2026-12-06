package com.vanguard.erp.service;

import com.vanguard.erp.dto.InventoryRequest;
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
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    @Transactional
    public Inventory updateInventory(InventoryRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        Inventory inventory = inventoryRepository.findByProductProductId(product.getProductId())
                .orElseGet(() -> Inventory.builder()
                        .product(product)
                        .quantity(0)
                        .build());

        inventory.setQuantity(request.getQuantity());
        return inventoryRepository.save(inventory);
    }
}
