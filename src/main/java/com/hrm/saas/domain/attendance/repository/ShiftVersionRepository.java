package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.ShiftVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShiftVersionRepository extends JpaRepository<ShiftVersion, UUID> {

    List<ShiftVersion> findAllByShiftIdAndTenantIdOrderByVersionNumberDesc(UUID shiftId, UUID tenantId);

    Optional<ShiftVersion> findByShiftIdAndTenantIdAndVersionNumber(UUID shiftId, UUID tenantId, Integer versionNumber);
}
