package com.vanguard.erp.service;

import com.vanguard.erp.dto.SaleRequest;
import com.vanguard.erp.model.Inventory;
import com.vanguard.erp.model.Product;
import com.vanguard.erp.model.Sale;
import com.vanguard.erp.repository.InventoryRepository;
import com.vanguard.erp.repository.ProductRepository;
import com.vanguard.erp.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    @Transactional
    public Sale logSale(SaleRequest request, String salespersonEmail) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        Inventory inventory = inventoryRepository.findByProductProductId(product.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Inventory record not found for product"));

        if (inventory.getQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException("Insufficient inventory. Available: " + inventory.getQuantity());
        }

        // Deduct inventory
        inventory.setQuantity(inventory.getQuantity() - request.getQuantity());
        inventoryRepository.save(inventory);

        // Create sale
        BigDecimal totalPrice = product.getPrice().multiply(new BigDecimal(request.getQuantity()));
        
        Sale sale = Sale.builder()
                .product(product)
                .quantity(request.getQuantity())
                .totalPrice(totalPrice)
                .salespersonEmail(salespersonEmail)
                .build();
        
        return saleRepository.save(sale);
    }
}
