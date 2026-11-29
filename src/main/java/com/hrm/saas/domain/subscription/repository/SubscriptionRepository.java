package com.hrm.saas.domain.subscription.repository;

import com.hrm.saas.domain.subscription.entity.Subscription;
import com.hrm.saas.domain.subscription.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    Optional<Subscription> findFirstByTenantIdAndStatusInOrderByCreatedAtDesc(UUID tenantId, List<SubscriptionStatus> statuses);

    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.plan p LEFT JOIN FETCH p.features WHERE s.tenant.id = :tenantId AND s.status IN :statuses ORDER BY s.createdAt DESC")
    List<Subscription> findByTenantIdAndStatusInWithPlanAndFeatures(@Param("tenantId") UUID tenantId, @Param("statuses") List<SubscriptionStatus> statuses);

    default Optional<Subscription> findActiveOrTrialingByTenantId(UUID tenantId) {
        List<Subscription> subs = findByTenantIdAndStatusInWithPlanAndFeatures(tenantId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIALING));
        return subs.isEmpty() ? Optional.empty() : Optional.of(subs.get(0));
    }

    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.plan p LEFT JOIN FETCH p.features WHERE s.id = :id")
    Optional<Subscription> findByIdWithPlanAndFeatures(@Param("id") UUID id);

    List<Subscription> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<Subscription> findByStatusAndCurrentPeriodEndBefore(SubscriptionStatus status, Instant cutoffTime);
}
