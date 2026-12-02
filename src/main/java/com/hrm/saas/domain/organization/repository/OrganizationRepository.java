package com.hrm.saas.domain.organization.repository;

import com.hrm.saas.domain.organization.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    Optional<Organization> findByTenantIdAndIsDeletedFalse(UUID tenantId);
}
