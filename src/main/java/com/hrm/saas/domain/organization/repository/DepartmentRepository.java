package com.hrm.saas.domain.organization.repository;

import com.hrm.saas.domain.organization.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    List<Department> findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(UUID tenantId);
    Optional<Department> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
    boolean existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(UUID tenantId, String code);
    boolean existsByTenantIdAndNameIgnoreCaseAndIsDeletedFalse(UUID tenantId, String name);
    boolean existsByParentDepartmentIdAndIsDeletedFalse(UUID parentDepartmentId);
    boolean existsByBranchIdAndIsDeletedFalse(UUID branchId);
    long countByTenantIdAndIsDeletedFalse(UUID tenantId);
}
