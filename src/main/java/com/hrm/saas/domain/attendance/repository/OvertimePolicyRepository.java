package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.OvertimePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OvertimePolicyRepository extends JpaRepository<OvertimePolicy, UUID> {

    List<OvertimePolicy> findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(UUID tenantId);

    Optional<OvertimePolicy> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    Optional<OvertimePolicy> findByTenantIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(UUID tenantId);

    Optional<OvertimePolicy> findByTenantIdAndBranchIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(UUID tenantId, UUID branchId);

    Optional<OvertimePolicy> findByTenantIdAndBranchIsNullAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(UUID tenantId);
}
