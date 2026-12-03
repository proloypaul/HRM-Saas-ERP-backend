package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeEmploymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeEmploymentHistoryRepository extends JpaRepository<EmployeeEmploymentHistory, UUID> {
    List<EmployeeEmploymentHistory> findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByEffectiveDateDescCreatedAtDesc(
            UUID employeeId, UUID tenantId);
}
