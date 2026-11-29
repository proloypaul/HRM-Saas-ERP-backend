package com.hrm.saas.domain.subscription.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.subscription.enums.FeatureType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(
        name = "plan_features",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_plan_feature_code", columnNames = {"plan_id", "feature_code"})
        },
        indexes = {
                @Index(name = "idx_plan_features_plan", columnList = "plan_id"),
                @Index(name = "idx_plan_features_code", columnList = "feature_code")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanFeature extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @Column(name = "feature_code", nullable = false, length = 80)
    private String featureCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "feature_type", nullable = false, length = 30)
    private FeatureType featureType;

    @Column(name = "is_enabled", nullable = false)
    @Builder.Default
    private Boolean isEnabled = true;

    /**
     * Numerical limit: -1 signifies Unlimited.
     */
    @Column(name = "limit_value")
    private Long limitValue;

    @Column(name = "is_overage_allowed", nullable = false)
    @Builder.Default
    private Boolean isOverageAllowed = false;

    @Column(name = "description", length = 255)
    private String description;
}
