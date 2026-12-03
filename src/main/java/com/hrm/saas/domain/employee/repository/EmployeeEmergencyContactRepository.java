package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeEmergencyContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeEmergencyContactRepository extends JpaRepository<EmployeeEmergencyContact, UUID> {
    List<EmployeeEmergencyContact> findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(UUID employeeId, UUID tenantId);
    Optional<EmployeeEmergencyContact> findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(UUID id, UUID employeeId, UUID tenantId);
}
