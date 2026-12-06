package com.vanguard.erp.controller;

import com.vanguard.erp.dto.OnboardingRequest;
import com.vanguard.erp.security.JwtUtil;
import com.vanguard.erp.service.TenantProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * Public controller for onboarding new tenants into the VanguardERP platform.
 * Now returns a JSON response with tenantId and an auto-generated JWT for the admin.
 */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class OnboardingController {

    private final TenantProvisioningService tenantProvisioningService;
    private final JwtUtil jwtUtil;

    @PostMapping("/onboard")
    public ResponseEntity<Map<String, String>> onboardTenant(@RequestBody OnboardingRequest request) {

        // Generate a clean, unique tenant ID based on the company name
        String rawName = request.getCompanyName().replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        String tenantId = rawName + "_" + UUID.randomUUID().toString().substring(0, 8);

        // Provision the database schema, tables, and admin user
        tenantProvisioningService.provisionNewTenant(
                tenantId,
                request.getCompanyName(),
                request.getAdminEmail(),
                request.getAdminName(),
                request.getAdminPassword()
        );

        // Generate a JWT for the newly created admin so they can immediately use the platform
        String token = jwtUtil.generateToken(request.getAdminEmail(), tenantId, "ADMIN");

        return ResponseEntity.ok(Map.of(
                "tenantId", tenantId,
                "message", "Successfully onboarded tenant: " + request.getCompanyName(),
                "token", token
        ));
    }
}
