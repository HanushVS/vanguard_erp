package com.vanguard.erp.multitenancy;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Provides Hibernate with the current tenant identifier by reading it from the TenantContext.
 * This is invoked by Hibernate to determine which tenant is currently active.
 */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    @Override
    public String resolveCurrentTenantIdentifier() {
        // Retrieve tenant ID from ThreadLocal context
        return TenantContext.getTenantId();
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        // Ensure that existing sessions are validated against the current tenant identifier
        return true;
    }
}
