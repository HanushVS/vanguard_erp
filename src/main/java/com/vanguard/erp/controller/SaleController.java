package com.vanguard.erp.controller;

import com.vanguard.erp.dto.SaleRequest;
import com.vanguard.erp.model.Sale;
import com.vanguard.erp.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    // Accessible to ANY authenticated user
    @GetMapping("/api/sales")
    public ResponseEntity<List<Sale>> getAllSales() {
        return ResponseEntity.ok(saleService.getAllSales());
    }

    // Accessible ONLY to ADMIN role
    @PostMapping("/api/admin/sales")
    public ResponseEntity<Sale> logSale(@RequestBody SaleRequest request, Authentication authentication) {
        // We pass the currently authenticated user's email as the salesperson
        String salespersonEmail = authentication.getName();
        return ResponseEntity.ok(saleService.logSale(request, salespersonEmail));
    }
}
