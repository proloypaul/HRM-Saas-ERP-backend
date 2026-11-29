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

    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.plan p LEFT JOIN FETCH p.features WHERE s.tenant.id = :tenantId AND s.status IN (com.hrm.saas.domain.subscription.enums.SubscriptionStatus.ACTIVE, com.hrm.saas.domain.subscription.enums.SubscriptionStatus.TRIALING) ORDER BY s.createdAt DESC")
    List<Subscription> findActiveOrTrialingListByTenantId(@Param("tenantId") UUID tenantId);

    default Optional<Subscription> findActiveOrTrialingByTenantId(UUID tenantId) {
        List<Subscription> list = findActiveOrTrialingListByTenantId(tenantId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.plan p LEFT JOIN FETCH p.features WHERE s.tenant.id = :tenantId AND s.status = com.hrm.saas.domain.subscription.enums.SubscriptionStatus.SUSPENDED ORDER BY s.createdAt DESC")
    List<Subscription> findSuspendedListByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.plan p LEFT JOIN FETCH p.features WHERE s.id = :id")
    Optional<Subscription> findByIdWithPlanAndFeatures(@Param("id") UUID id);

    List<Subscription> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<Subscription> findByStatusAndCurrentPeriodEndBefore(SubscriptionStatus status, Instant cutoffTime);
}
