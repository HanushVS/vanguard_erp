package com.vanguard.erp.multitenancy;

import lombok.extern.slf4j.Slf4j;

/**
 * Utility class to hold the tenantId for the current thread.
 * This is populated by the JwtAuthenticationFilter and used by Hibernate
 * to resolve the current tenant schema.
 */
@Slf4j
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new InheritableThreadLocal<>();

    // The default schema where our ledger tables (like tenants) reside.
    public static final String DEFAULT_TENANT = "public";

    private TenantContext() {
        // Private constructor to prevent instantiation of utility class
    }

    public static void setTenantId(String tenantId) {
        log.debug("Setting current tenant to: {}", tenantId);
        CURRENT_TENANT.set(tenantId);
    }

    public static String getTenantId() {
        return CURRENT_TENANT.get() != null ? CURRENT_TENANT.get() : DEFAULT_TENANT;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
        log.debug("Cleared current tenant from context");
    }
}
