package com.vanguard.erp.multitenancy;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * MultiTenantConnectionProvider implementation that switches the PostgreSQL schema dynamically.
 * In Hibernate 6, this implements MultiTenantConnectionProvider<String>.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantConnectionProvider implements MultiTenantConnectionProvider<String> {

    private final DataSource dataSource;

    @Override
    public Connection getAnyConnection() throws SQLException {
        // Return a default connection without any schema switching
        return dataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        final Connection connection = getAnyConnection();
        try (java.sql.Statement stmt = connection.createStatement()) {
            System.out.println("-----> MULTI-TENANT SWITCH TO SCHEMA: " + tenantIdentifier);
            stmt.execute("SET search_path TO \"" + tenantIdentifier + "\"");
            log.debug("Switched connection schema to: {}", tenantIdentifier);
        } catch (SQLException e) {
            throw new SQLException("Could not switch to schema: " + tenantIdentifier, e);
        }
        return connection;
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        try (java.sql.Statement stmt = connection.createStatement()) {
            System.out.println("-----> MULTI-TENANT REVERT TO PUBLIC");
            stmt.execute("SET search_path TO public");
            log.debug("Reverted connection schema to default public");
        } catch (SQLException e) {
            throw new SQLException("Could not reset schema to default", e);
        }
        connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return unwrapType.isInstance(this);
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        if (isUnwrappableAs(unwrapType)) {
            return unwrapType.cast(this);
        }
        return null;
    }
}
