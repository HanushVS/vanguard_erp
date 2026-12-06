package com.vanguard.erp.security;

import com.vanguard.erp.multitenancy.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Intercepts incoming HTTP requests to extract the JWT,
 * set the Spring Security context (with role-based authorities),
 * and set the TenantContext for database routing.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;
        final String tenantId;
        final String role;

        // Bypass if no valid Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        try {
            username = jwtUtil.extractUsername(jwt);
            tenantId = jwtUtil.extractTenantId(jwt);
            role = jwtUtil.extractRole(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Ensure the token is valid (not expired)
                if (!jwtUtil.isTokenExpired(jwt)) {

                    // Build role-based authorities (e.g., ROLE_ADMIN or ROLE_USER)
                    List<SimpleGrantedAuthority> authorities = List.of(
                            new SimpleGrantedAuthority("ROLE_" + (role != null ? role.toUpperCase() : "USER"))
                    );

                    // 1. Set the Spring Security Authentication with role authorities
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            username, null, authorities
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    // 2. Set the TenantContext for database routing
                    if (tenantId != null && !tenantId.isEmpty()) {
                        TenantContext.setTenantId(tenantId);
                        log.debug("TenantContext set to '{}', role '{}'", tenantId, role);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse JWT token or set context: {}", e.getMessage());
        }

        try {
            // Continue with the filter chain
            filterChain.doFilter(request, response);
        } finally {
            // ALWAYS clear the TenantContext after the request
            TenantContext.clear();
        }
    }
}
