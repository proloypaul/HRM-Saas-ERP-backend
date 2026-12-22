package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.WorkScheduleDay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkScheduleDayRepository extends JpaRepository<WorkScheduleDay, UUID> {

    @Query("""
            SELECT d FROM WorkScheduleDay d
            LEFT JOIN FETCH d.shift
            WHERE d.tenant.id = :tenantId
              AND d.isDeleted = false
            """)
    List<WorkScheduleDay> findAllByTenantIdWithShift(@Param("tenantId") UUID tenantId);

    List<WorkScheduleDay> findAllByWorkScheduleIdAndTenantIdAndIsDeletedFalse(UUID workScheduleId, UUID tenantId);

    Optional<WorkScheduleDay> findByWorkScheduleIdAndDayOfWeekAndTenantIdAndIsDeletedFalse(
            UUID workScheduleId, DayOfWeek dayOfWeek, UUID tenantId);

    void deleteAllByWorkScheduleIdAndTenantId(UUID workScheduleId, UUID tenantId);
}
