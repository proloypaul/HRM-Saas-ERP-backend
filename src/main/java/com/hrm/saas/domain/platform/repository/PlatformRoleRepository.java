package com.hrm.saas.domain.platform.repository;

import com.hrm.saas.domain.platform.entity.PlatformRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlatformRoleRepository extends JpaRepository<PlatformRole, UUID> {
    Optional<PlatformRole> findByCodeIgnoreCase(String code);
}
