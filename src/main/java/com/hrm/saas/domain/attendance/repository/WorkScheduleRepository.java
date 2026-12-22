package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, UUID> {

    List<WorkSchedule> findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(UUID tenantId);

    Optional<WorkSchedule> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    Optional<WorkSchedule> findByTenantIdAndIsDefaultTrueAndIsDeletedFalse(UUID tenantId);

    boolean existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(UUID tenantId, String code);
}
