package com.hrm.saas.domain.organization.repository;

import com.hrm.saas.domain.organization.entity.Designation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DesignationRepository extends JpaRepository<Designation, UUID> {
    List<Designation> findAllByTenantIdAndIsDeletedFalseOrderByLevelDescTitleAsc(UUID tenantId);
    Optional<Designation> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
    boolean existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(UUID tenantId, String code);
    boolean existsByTenantIdAndTitleIgnoreCaseAndIsDeletedFalse(UUID tenantId, String title);
}
