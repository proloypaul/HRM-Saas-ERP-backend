package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.AttendanceAdjustmentRequest;
import com.hrm.saas.domain.attendance.enums.AdjustmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceAdjustmentRequestRepository extends JpaRepository<AttendanceAdjustmentRequest, UUID> {

    @EntityGraph(attributePaths = {"employee", "attendanceRecord"})
    Page<AttendanceAdjustmentRequest> findAllByTenantIdAndIsDeletedFalseOrderByCreatedAtDesc(
            UUID tenantId, Pageable pageable);

    @EntityGraph(attributePaths = {"employee", "attendanceRecord"})
    Page<AttendanceAdjustmentRequest> findAllByTenantIdAndStatusAndIsDeletedFalseOrderByCreatedAtDesc(
            UUID tenantId, AdjustmentStatus status, Pageable pageable);

    Optional<AttendanceAdjustmentRequest> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
}
