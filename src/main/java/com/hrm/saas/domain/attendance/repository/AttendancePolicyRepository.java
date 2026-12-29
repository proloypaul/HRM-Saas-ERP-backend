package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.AttendancePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendancePolicyRepository extends JpaRepository<AttendancePolicy, UUID> {

    List<AttendancePolicy> findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(UUID tenantId);

    Optional<AttendancePolicy> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    Optional<AttendancePolicy> findByTenantIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(UUID tenantId);

    Optional<AttendancePolicy> findByTenantIdAndBranchIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(UUID tenantId, UUID branchId);

    Optional<AttendancePolicy> findByTenantIdAndBranchIsNullAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(UUID tenantId);
}
