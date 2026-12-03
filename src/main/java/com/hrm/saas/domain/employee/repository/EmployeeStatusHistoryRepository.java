package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeStatusHistoryRepository extends JpaRepository<EmployeeStatusHistory, UUID> {
    List<EmployeeStatusHistory> findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByEffectiveDateDescCreatedAtDesc(
            UUID employeeId, UUID tenantId);
}
