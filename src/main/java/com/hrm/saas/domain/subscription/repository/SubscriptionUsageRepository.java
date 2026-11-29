package com.hrm.saas.domain.subscription.repository;

import com.hrm.saas.domain.subscription.entity.SubscriptionUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriptionUsageRepository extends JpaRepository<SubscriptionUsage, UUID> {

    List<SubscriptionUsage> findBySubscriptionId(UUID subscriptionId);

    List<SubscriptionUsage> findByTenantId(UUID tenantId);

    Optional<SubscriptionUsage> findBySubscriptionIdAndFeatureCodeAndPeriodStart(
            UUID subscriptionId,
            String featureCode,
            Instant periodStart
    );

    Optional<SubscriptionUsage> findFirstByTenantIdAndFeatureCodeOrderByPeriodEndDesc(
            UUID tenantId,
            String featureCode
    );
}
