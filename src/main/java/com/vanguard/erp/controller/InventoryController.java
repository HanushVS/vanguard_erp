package com.vanguard.erp.controller;

import com.vanguard.erp.dto.InventoryRequest;
import com.vanguard.erp.model.Inventory;
import com.vanguard.erp.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // Accessible to ANY authenticated user
    @GetMapping("/api/inventory")
    public ResponseEntity<List<Inventory>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    // Accessible ONLY to ADMIN role
    @PutMapping("/api/admin/inventory")
    public ResponseEntity<Inventory> updateInventory(@RequestBody InventoryRequest request) {
        return ResponseEntity.ok(inventoryService.updateInventory(request));
    }
}
