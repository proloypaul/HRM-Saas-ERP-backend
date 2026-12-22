package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.AttendanceCalculationSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceCalculationSnapshotRepository extends JpaRepository<AttendanceCalculationSnapshot, UUID> {

    Optional<AttendanceCalculationSnapshot> findFirstByAttendanceRecordIdAndTenantIdOrderByCalculatedAtDesc(
            UUID attendanceRecordId, UUID tenantId);
}
