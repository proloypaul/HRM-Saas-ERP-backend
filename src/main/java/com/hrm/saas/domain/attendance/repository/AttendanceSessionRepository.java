package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.AttendanceSession;
import com.hrm.saas.domain.attendance.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, UUID> {

    List<AttendanceSession> findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
            UUID attendanceRecordId, UUID tenantId);

    Optional<AttendanceSession> findFirstByTenantIdAndEmployeeIdAndSessionStatusAndIsDeletedFalseOrderByCheckInTimeDesc(
            UUID tenantId, UUID employeeId, SessionStatus sessionStatus);

    boolean existsByTenantIdAndEmployeeIdAndSessionStatusAndIsDeletedFalse(
            UUID tenantId, UUID employeeId, SessionStatus sessionStatus);

    List<AttendanceSession> findAllByTenantIdAndSessionStatusAndIsDeletedFalse(
            UUID tenantId, SessionStatus sessionStatus);

    Optional<AttendanceSession> findByTenantIdAndEmployeeIdAndIdempotencyKeyAndIsDeletedFalse(
            UUID tenantId, UUID employeeId, String idempotencyKey);
}
