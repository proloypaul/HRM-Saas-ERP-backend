package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRecordRepository
        extends JpaRepository<AttendanceRecord, UUID>, JpaSpecificationExecutor<AttendanceRecord> {

    @EntityGraph(attributePaths = {"employee", "shift"})
    Optional<AttendanceRecord> findByTenantIdAndEmployeeIdAndAttendanceDateAndIsDeletedFalse(
            UUID tenantId, UUID employeeId, LocalDate attendanceDate);

    Optional<AttendanceRecord> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    @EntityGraph(attributePaths = {"employee", "shift"})
    List<AttendanceRecord> findAllByTenantIdAndAttendanceDateAndIsDeletedFalse(
            UUID tenantId, LocalDate attendanceDate);

    @EntityGraph(attributePaths = {"employee", "shift"})
    List<AttendanceRecord> findAllByTenantIdAndEmployeeIdAndAttendanceDateBetweenAndIsDeletedFalseOrderByAttendanceDateAsc(
            UUID tenantId, UUID employeeId, LocalDate startDate, LocalDate endDate);
}
