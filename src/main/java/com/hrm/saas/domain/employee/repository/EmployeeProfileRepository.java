package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeProfileRepository extends JpaRepository<EmployeeProfile, UUID> {
    Optional<EmployeeProfile> findByEmployeeIdAndTenantIdAndIsDeletedFalse(UUID employeeId, UUID tenantId);
}
