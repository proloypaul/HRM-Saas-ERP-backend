package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, UUID>, JpaSpecificationExecutor<Shift> {

    Optional<Shift> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    boolean existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(UUID tenantId, String code);
}
