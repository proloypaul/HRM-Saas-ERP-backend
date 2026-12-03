package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeContactRepository extends JpaRepository<EmployeeContact, UUID> {
    List<EmployeeContact> findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(UUID employeeId, UUID tenantId);
    Optional<EmployeeContact> findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(UUID id, UUID employeeId, UUID tenantId);
}
