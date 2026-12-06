package com.vanguard.erp.service;

import com.vanguard.erp.dto.UserResponse;
import com.vanguard.erp.model.TenantUser;
import com.vanguard.erp.multitenancy.TenantContext;
import com.vanguard.erp.security.JwtUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages user operations within a tenant's isolated schema.
 * All queries execute against the schema set in TenantContext.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    @PersistenceContext
    private final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Authenticates a user and returns a JWT token.
     * The TenantContext MUST be set before calling this method.
     */
    @Transactional(readOnly = true)
    public String authenticate(String email, String password, String tenantId) {
        @SuppressWarnings("unchecked")
        List<TenantUser> users = entityManager
                .createQuery("SELECT u FROM TenantUser u WHERE u.email = :email")
                .setParameter("email", email)
                .getResultList();

        if (users.isEmpty()) {
            throw new RuntimeException("Invalid email or password.");
        }

        TenantUser user = users.get(0);

        // Verify the password against the stored BCrypt hash
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password.");
        }

        log.info("User '{}' authenticated in tenant '{}'", email, tenantId);

        // Generate JWT with tenantId AND role
        return jwtUtil.generateToken(user.getEmail(), tenantId, user.getRole());
    }

    /**
     * Creates a new user inside the current tenant's schema.
     * Enforces the one-admin-per-tenant rule.
     */
    @Transactional
    public UserResponse createUser(String fullName, String email, String password, String role) {
        // Enforce one admin per tenant
        if ("ADMIN".equalsIgnoreCase(role)) {
            Long adminCount = (Long) entityManager
                    .createQuery("SELECT COUNT(u) FROM TenantUser u WHERE u.role = 'ADMIN'")
                    .getSingleResult();
            if (adminCount > 0) {
                throw new RuntimeException("This tenant already has an Admin. Only one Admin is allowed per company.");
            }
        }

        // Check for duplicate email
        Long emailCount = (Long) entityManager
                .createQuery("SELECT COUNT(u) FROM TenantUser u WHERE u.email = :email")
                .setParameter("email", email)
                .getSingleResult();
        if (emailCount > 0) {
            throw new RuntimeException("A user with this email already exists in your company.");
        }

        TenantUser user = TenantUser.builder()
                .fullName(fullName)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role.toUpperCase())
                .build();

        entityManager.persist(user);
        log.info("Created user '{}' with role '{}' in tenant '{}'", email, role, TenantContext.getTenantId());

        return toResponse(user);
    }

    /**
     * Returns all users in the current tenant's schema. Admin-only operation.
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<UserResponse> getAllUsers() {
        List<TenantUser> users = entityManager
                .createQuery("SELECT u FROM TenantUser u ORDER BY u.createdAt DESC")
                .getResultList();
        return users.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Returns the profile of a specific user by email.
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        @SuppressWarnings("unchecked")
        List<TenantUser> users = entityManager
                .createQuery("SELECT u FROM TenantUser u WHERE u.email = :email")
                .setParameter("email", email)
                .getResultList();

        if (users.isEmpty()) {
            throw new RuntimeException("User not found.");
        }

        return toResponse(users.get(0));
    }

    /**
     * Converts a TenantUser entity to a safe UserResponse DTO (no password hash).
     */
    private UserResponse toResponse(TenantUser user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "Just now")
                .build();
    }
}
