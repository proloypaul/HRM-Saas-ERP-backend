package com.hrm.saas.domain.subscription.repository;

import com.hrm.saas.domain.subscription.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlanRepository extends JpaRepository<Plan, UUID> {

    Optional<Plan> findByCode(String code);

    boolean existsByCode(String code);

    List<Plan> findByIsActiveTrueOrderBySortOrderAsc();

    List<Plan> findByIsActiveTrueAndIsPublicTrueOrderBySortOrderAsc();

    @Query("SELECT p FROM Plan p LEFT JOIN FETCH p.features WHERE p.id = :id")
    Optional<Plan> findByIdWithFeatures(@Param("id") UUID id);

    @Query("SELECT p FROM Plan p LEFT JOIN FETCH p.features WHERE p.code = :code")
    Optional<Plan> findByCodeWithFeatures(@Param("code") String code);

    @Query("SELECT DISTINCT p FROM Plan p LEFT JOIN FETCH p.features WHERE p.isActive = true ORDER BY p.sortOrder ASC")
    List<Plan> findAllActiveWithFeatures();
}
