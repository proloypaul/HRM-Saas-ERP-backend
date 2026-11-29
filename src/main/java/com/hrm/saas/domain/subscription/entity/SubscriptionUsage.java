package com.hrm.saas.domain.subscription.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "subscription_usages",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_sub_feature_period", columnNames = {"subscription_id", "feature_code", "period_start"})
        },
        indexes = {
                @Index(name = "idx_usages_subscription", columnList = "subscription_id"),
                @Index(name = "idx_usages_tenant", columnList = "tenant_id"),
                @Index(name = "idx_usages_feature_code", columnList = "feature_code")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionUsage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(name = "feature_code", nullable = false, length = 80)
    private String featureCode;

    @Column(name = "current_value", nullable = false)
    @Builder.Default
    private Long currentValue = 0L;

    @Column(name = "allocated_limit", nullable = false)
    private Long allocatedLimit;

    @Column(name = "period_start", nullable = false)
    private Instant periodStart;

    @Column(name = "period_end", nullable = false)
    private Instant periodEnd;

    @Column(name = "last_recorded_at", nullable = false)
    @Builder.Default
    private Instant lastRecordedAt = Instant.now();
}
