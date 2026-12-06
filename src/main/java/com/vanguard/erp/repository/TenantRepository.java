package com.vanguard.erp.repository;

import com.vanguard.erp.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Tenant central ledger management.
 * Always targets the 'public' schema ledger database table.
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, String> {
}
