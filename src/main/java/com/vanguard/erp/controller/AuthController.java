package com.vanguard.erp.controller;

import com.vanguard.erp.dto.LoginRequest;
import com.vanguard.erp.multitenancy.TenantContext;
import com.vanguard.erp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Public controller for user authentication.
 * Login endpoint is public because the user doesn't have a token yet.
 */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * Authenticates a user against their tenant's schema and returns a JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {
        // MUST set TenantContext BEFORE calling any @Transactional service method
        // otherwise Hibernate acquires a connection for the 'public' schema
        TenantContext.setTenantId(request.getTenantId());
        try {
            String token = userService.authenticate(
                    request.getEmail(),
                    request.getPassword(),
                    request.getTenantId()
            );

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "message", "Login successful"
            ));
        } finally {
            TenantContext.clear();
        }
    }
}
