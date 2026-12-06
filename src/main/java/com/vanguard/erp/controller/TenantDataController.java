package com.vanguard.erp.controller;

import com.vanguard.erp.model.Employee;
import com.vanguard.erp.model.Inventory;
import com.vanguard.erp.repository.EmployeeRepository;
import com.vanguard.erp.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller managing tenant-specific ERP data.
 * All these endpoints are authenticated, meaning the tenant schema
 * will be dynamically routed using the JWT tenantId claim.
 */
@RestController
@RequestMapping("/api/erp")
@RequiredArgsConstructor
public class TenantDataController {

    private final InventoryRepository inventoryRepository;
    private final EmployeeRepository employeeRepository;

    @GetMapping("/inventory")
    public ResponseEntity<List<Inventory>> getInventory() {
        return ResponseEntity.ok(inventoryRepository.findAll());
    }

    @PostMapping("/inventory")
    public ResponseEntity<Inventory> createInventory(@RequestBody Inventory item) {
        return ResponseEntity.ok(inventoryRepository.save(item));
    }

    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getEmployees() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }

    @PostMapping("/employees")
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        return ResponseEntity.ok(employeeRepository.save(employee));
    }
}
