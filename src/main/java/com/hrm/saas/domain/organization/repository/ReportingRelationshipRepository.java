package com.hrm.saas.domain.organization.repository;

import com.hrm.saas.domain.organization.entity.ReportingRelationship;
import com.hrm.saas.domain.organization.enums.ReportingRelationshipType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportingRelationshipRepository extends JpaRepository<ReportingRelationship, UUID> {
    List<ReportingRelationship> findAllByTenantIdAndIsDeletedFalse(UUID tenantId);
    Optional<ReportingRelationship> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
    boolean existsByTenantIdAndPositionIdAndReportsToPositionIdAndRelationshipTypeAndIsDeletedFalse(
            UUID tenantId, UUID positionId, UUID reportsToPositionId, ReportingRelationshipType relationshipType);
    boolean existsByPositionIdOrReportsToPositionIdAndIsDeletedFalse(UUID positionId, UUID reportsToPositionId);
}
