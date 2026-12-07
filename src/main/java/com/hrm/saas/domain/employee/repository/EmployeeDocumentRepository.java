package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, UUID> {
    List<EmployeeDocument> findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByCreatedAtDesc(UUID employeeId, UUID tenantId);
    Optional<EmployeeDocument> findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(UUID id, UUID employeeId, UUID tenantId);
}
