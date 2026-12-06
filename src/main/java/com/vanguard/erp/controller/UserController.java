package com.vanguard.erp.controller;

import com.vanguard.erp.dto.RegisterRequest;
import com.vanguard.erp.dto.UserResponse;
import com.vanguard.erp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for user management within a tenant.
 * - /api/admin/** endpoints are restricted to ADMIN role by SecurityConfig.
 * - /api/users/** endpoints are accessible to any authenticated user.
 */
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // =============================================
    // ADMIN-ONLY Endpoints
    // =============================================

    /**
     * List all users in the current tenant. Admin-only.
     */
    @GetMapping("/api/admin/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Register a new user in the current tenant. Admin-only.
     * Enforces the one-admin rule inside UserService.
     */
    @PostMapping("/api/admin/users")
    public ResponseEntity<UserResponse> registerUser(@RequestBody RegisterRequest request) {
        UserResponse user = userService.createUser(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                request.getRole()
        );
        return ResponseEntity.ok(user);
    }

    // =============================================
    // ANY AUTHENTICATED USER Endpoints
    // =============================================

    /**
     * Get the current authenticated user's profile.
     * The email comes from the JWT subject (set by the auth filter).
     */
    @GetMapping("/api/users/me")
    public ResponseEntity<UserResponse> getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }
}
