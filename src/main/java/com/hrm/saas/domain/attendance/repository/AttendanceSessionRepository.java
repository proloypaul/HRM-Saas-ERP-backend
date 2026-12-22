package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.AttendanceSession;
import com.hrm.saas.domain.attendance.enums.SessionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, UUID> {

    List<AttendanceSession> findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
            UUID attendanceRecordId, UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM AttendanceSession s
            WHERE s.tenant.id = :tenantId
              AND s.employee.id = :employeeId
              AND s.sessionStatus = :status
              AND s.isDeleted = false
            ORDER BY s.checkInTime DESC
            """)
    List<AttendanceSession> findOpenSessionsForUpdate(
            @Param("tenantId") UUID tenantId,
            @Param("employeeId") UUID employeeId,
            @Param("status") SessionStatus status,
            Pageable pageable);

    Optional<AttendanceSession> findFirstByTenantIdAndEmployeeIdAndSessionStatusAndIsDeletedFalseOrderByCheckInTimeDesc(
            UUID tenantId, UUID employeeId, SessionStatus sessionStatus);

    boolean existsByTenantIdAndEmployeeIdAndSessionStatusAndIsDeletedFalse(
            UUID tenantId, UUID employeeId, SessionStatus sessionStatus);

    List<AttendanceSession> findAllByTenantIdAndSessionStatusAndIsDeletedFalse(
            UUID tenantId, SessionStatus sessionStatus);

    Optional<AttendanceSession> findByTenantIdAndEmployeeIdAndIdempotencyKeyAndIsDeletedFalse(
            UUID tenantId, UUID employeeId, String idempotencyKey);
}
