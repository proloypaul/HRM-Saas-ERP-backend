package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.AttendancePeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendancePeriodRepository extends JpaRepository<AttendancePeriod, UUID> {

    Optional<AttendancePeriod> findByTenantIdAndPeriodYearAndPeriodMonthAndIsDeletedFalse(
            UUID tenantId, Integer periodYear, Integer periodMonth);
}
