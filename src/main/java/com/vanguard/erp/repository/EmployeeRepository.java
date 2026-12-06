package com.vanguard.erp.repository;

import com.vanguard.erp.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Tenant-specific Employee operations.
 * Will execute queries against the active tenant schema.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
