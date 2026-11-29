package com.hrm.saas.domain.subscription.repository;

import com.hrm.saas.domain.subscription.entity.PlanFeature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlanFeatureRepository extends JpaRepository<PlanFeature, UUID> {

    List<PlanFeature> findByPlanId(UUID planId);

    Optional<PlanFeature> findByPlanIdAndFeatureCode(UUID planId, String featureCode);

    void deleteByPlanId(UUID planId);
}
