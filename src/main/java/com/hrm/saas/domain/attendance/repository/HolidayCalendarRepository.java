package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.HolidayCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HolidayCalendarRepository extends JpaRepository<HolidayCalendar, UUID> {

    List<HolidayCalendar> findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(UUID tenantId);

    Optional<HolidayCalendar> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    Optional<HolidayCalendar> findByTenantIdAndIsDefaultTrueAndIsDeletedFalse(UUID tenantId);

    boolean existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(UUID tenantId, String code);
}
