package com.hrm.saas.domain.organization.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.organization.enums.ReportingRelationshipType;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(
        name = "reporting_relationships",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_reporting_rel_tenant_pos_sup_type",
                        columnNames = {"tenant_id", "position_id", "reports_to_position_id", "relationship_type"}
                )
        },
        indexes = {
                @Index(name = "idx_reporting_rel_tenant", columnList = "tenant_id"),
                @Index(name = "idx_reporting_rel_position", columnList = "position_id"),
                @Index(name = "idx_reporting_rel_supervisor", columnList = "reports_to_position_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportingRelationship extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "position_id", nullable = false)
    private JobPosition position;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reports_to_position_id", nullable = false)
    private JobPosition reportsToPosition;

    @Enumerated(EnumType.STRING)
    @Column(name = "relationship_type", nullable = false, length = 30)
    @Builder.Default
    private ReportingRelationshipType relationshipType = ReportingRelationshipType.PRIMARY;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
