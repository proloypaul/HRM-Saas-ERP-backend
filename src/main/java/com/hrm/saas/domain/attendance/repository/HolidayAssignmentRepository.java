package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.HolidayAssignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HolidayAssignmentRepository extends JpaRepository<HolidayAssignment, UUID> {

    @EntityGraph(attributePaths = {"holidayCalendar", "branch", "department"})
    List<HolidayAssignment> findAllByTenantIdAndIsDeletedFalse(UUID tenantId);

    @EntityGraph(attributePaths = {"holidayCalendar", "branch", "department"})
    List<HolidayAssignment> findAllByHolidayCalendarIdAndTenantIdAndIsDeletedFalse(
            UUID holidayCalendarId, UUID tenantId);
}
