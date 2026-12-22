package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, UUID> {

    List<Holiday> findAllByHolidayCalendarIdAndTenantIdAndIsDeletedFalseOrderByHolidayDateAsc(
            UUID holidayCalendarId, UUID tenantId);

    List<Holiday> findAllByHolidayCalendarIdAndTenantIdAndIsActiveTrueAndIsDeletedFalse(
            UUID holidayCalendarId, UUID tenantId);

    Optional<Holiday> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    List<Holiday> findAllByHolidayCalendarIdAndHolidayDateAndTenantIdAndIsActiveTrueAndIsDeletedFalse(
            UUID holidayCalendarId, LocalDate holidayDate, UUID tenantId);
}
