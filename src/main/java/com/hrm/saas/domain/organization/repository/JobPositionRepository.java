package com.hrm.saas.domain.organization.repository;

import com.hrm.saas.domain.organization.entity.JobPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobPositionRepository extends JpaRepository<JobPosition, UUID> {
    List<JobPosition> findAllByTenantIdAndIsDeletedFalseOrderByTitleAsc(UUID tenantId);
    Optional<JobPosition> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
    boolean existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(UUID tenantId, String code);
    boolean existsByDepartmentIdAndIsDeletedFalse(UUID departmentId);
    boolean existsByDesignationIdAndIsDeletedFalse(UUID designationId);
    boolean existsByBranchIdAndIsDeletedFalse(UUID branchId);
    boolean existsByWorkLocationIdAndIsDeletedFalse(UUID workLocationId);
}
