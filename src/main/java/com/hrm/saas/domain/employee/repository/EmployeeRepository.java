package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {
    Optional<Employee> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    Optional<Employee> findByUserIdAndTenantIdAndIsDeletedFalse(UUID userId, UUID tenantId);

    java.util.List<Employee> findAllByTenantIdAndIsDeletedFalse(UUID tenantId);
    boolean existsByTenantIdAndEmployeeCodeIgnoreCaseAndIsDeletedFalse(UUID tenantId, String employeeCode);
    boolean existsByTenantIdAndWorkEmailIgnoreCaseAndIsDeletedFalse(UUID tenantId, String workEmail);
    long countByTenantIdAndStatusInAndIsDeletedFalse(UUID tenantId, List<EmployeeStatus> statuses);
    Optional<Employee> findByTenantIdAndUserIdAndIsDeletedFalse(UUID tenantId, UUID userId);
}
