package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeExperienceRepository extends JpaRepository<EmployeeExperience, UUID> {
    List<EmployeeExperience> findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByStartDateDesc(UUID employeeId, UUID tenantId);
    Optional<EmployeeExperience> findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(UUID id, UUID employeeId, UUID tenantId);
}
