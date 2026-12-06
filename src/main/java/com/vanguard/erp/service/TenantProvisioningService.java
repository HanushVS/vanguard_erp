package com.vanguard.erp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Service responsible for orchestrating the multi-tenant onboarding process.
 * Schema creation and Flyway run on direct JDBC (auto-commit) to avoid
 * transaction deadlocks with the JPA EntityManager.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantProvisioningService {

    private final DataSource dataSource;
    private final PasswordEncoder passwordEncoder;

    /**
     * Provisions a new tenant. The operations are ordered to avoid deadlocks:
     * 1. Create schema via direct JDBC (auto-committed immediately)
     * 2. Run Flyway migrations via its own connection
     * 3. Insert admin user via direct JDBC
     * 4. Register tenant in public ledger via JPA (transactional)
     */
    public void provisionNewTenant(String tenantId, String companyName,
                                    String adminEmail, String adminName, String adminPassword) {
        log.info("Starting provisioning for tenant: {}", tenantId);

        // 1. Create the schema using direct JDBC (auto-commit, no JPA transaction)
        createSchema(tenantId);

        // 2. Run Flyway migrations against the new schema
        runFlywayMigrations(tenantId);

        // 3. Create the initial Admin user inside the new schema
        createAdminUser(tenantId, adminName, adminEmail, adminPassword);

        // 4. Register tenant in the public ledger
        registerTenant(tenantId, companyName, adminEmail);

        log.info("Successfully provisioned tenant: {}", tenantId);
    }

    /**
     * Creates the schema using a direct JDBC connection with auto-commit.
     * This avoids deadlocks with Flyway which uses its own connections.
     */
    private void createSchema(String schemaName) {
        log.debug("Executing CREATE SCHEMA for: {}", schemaName);
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            conn.setAutoCommit(true);
            stmt.execute("CREATE SCHEMA IF NOT EXISTS \"" + schemaName + "\"");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create schema: " + schemaName, e);
        }
    }

    private void runFlywayMigrations(String schemaName) {
        log.debug("Running Flyway migrations for schema: {}", schemaName);
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/tenant")
                .schemas(schemaName)
                .load();
        flyway.migrate();
    }

    /**
     * Creates the Admin user via direct JDBC to avoid JPA routing conflicts
     * during the provisioning flow (TenantContext is not set at this point).
     */
    private void createAdminUser(String schemaName, String adminName, String adminEmail, String adminPassword) {
        log.debug("Creating admin user for schema: {}", schemaName);
        String hashedPassword = passwordEncoder.encode(adminPassword);
        String sql = "INSERT INTO \"" + schemaName + "\".users (full_name, email, password_hash, role) VALUES (?, ?, ?, 'ADMIN')";

        try (Connection conn = dataSource.getConnection();
             var pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(true);
            pstmt.setString(1, adminName);
            pstmt.setString(2, adminEmail);
            pstmt.setString(3, hashedPassword);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create admin user in schema: " + schemaName, e);
        }
        log.info("Admin user '{}' created in schema '{}'", adminEmail, schemaName);
    }

    /**
     * Registers the tenant in the public.tenants ledger using direct JDBC.
     * We use JDBC here instead of JPA to avoid Spring's @Transactional
     * proxy limitation (self-calls within the same class bypass the proxy).
     */
    private void registerTenant(String tenantId, String companyName, String adminEmail) {
        log.debug("Registering tenant '{}' in public ledger", tenantId);
        
        String createTableSql = "CREATE TABLE IF NOT EXISTS public.tenants (" +
                "tenant_id VARCHAR(50) PRIMARY KEY, " +
                "company_name VARCHAR(100) NOT NULL, " +
                "admin_email VARCHAR(100) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
                
        String insertSql = "INSERT INTO public.tenants (tenant_id, company_name, admin_email) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(true);
            
            // Self-healing: ensure the public table exists
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSql);
            }
            
            // Insert the tenant
            try (var pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, tenantId);
                pstmt.setString(2, companyName);
                pstmt.setString(3, adminEmail);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to register tenant in public ledger: " + tenantId, e);
        }
    }
}
