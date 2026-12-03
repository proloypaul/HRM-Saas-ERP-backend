package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeAddressRepository extends JpaRepository<EmployeeAddress, UUID> {
    List<EmployeeAddress> findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(UUID employeeId, UUID tenantId);
    Optional<EmployeeAddress> findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(UUID id, UUID employeeId, UUID tenantId);
}
