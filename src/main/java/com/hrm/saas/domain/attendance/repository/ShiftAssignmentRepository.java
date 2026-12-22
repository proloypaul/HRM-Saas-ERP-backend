package com.hrm.saas.domain.attendance.repository;

import com.hrm.saas.domain.attendance.entity.ShiftAssignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, UUID> {

    @EntityGraph(attributePaths = {"employee", "shift", "workSchedule"})
    List<ShiftAssignment> findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByEffectiveFromDesc(
            UUID employeeId, UUID tenantId);

    @Query("""
            SELECT sa FROM ShiftAssignment sa
            WHERE sa.tenant.id = :tenantId
              AND sa.employee.id = :employeeId
              AND sa.isDeleted = false
              AND sa.isActive = true
              AND sa.effectiveFrom <= :date
              AND (sa.effectiveTo IS NULL OR sa.effectiveTo >= :date)
            ORDER BY sa.effectiveFrom DESC
            """)
    Optional<ShiftAssignment> findActiveAssignmentForDate(
            @Param("tenantId") UUID tenantId,
            @Param("employeeId") UUID employeeId,
            @Param("date") LocalDate date);

    @Query("""
            SELECT COUNT(sa) > 0 FROM ShiftAssignment sa
            WHERE sa.tenant.id = :tenantId
              AND sa.employee.id = :employeeId
              AND sa.isDeleted = false
              AND sa.isActive = true
              AND (:excludeId IS NULL OR sa.id <> :excludeId)
              AND (sa.effectiveTo IS NULL OR sa.effectiveTo >= :from)
              AND (:to IS NULL OR sa.effectiveFrom <= :to)
            """)
    boolean existsOverlappingAssignment(
            @Param("tenantId") UUID tenantId,
            @Param("employeeId") UUID employeeId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("excludeId") UUID excludeId);
}
