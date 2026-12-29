package com.hrm.saas.domain.attendance.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "attendance_policies", indexes = {
    @Index(name = "idx_att_policy_tenant", columnList = "tenant_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendancePolicy extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "allow_multiple_check_ins", nullable = false)
    @Builder.Default
    private Boolean allowMultipleCheckIns = false;

    @Column(name = "require_geo_location", nullable = false)
    @Builder.Default
    private Boolean requireGeoLocation = false;

    @Column(name = "require_approval_for_adjustment", nullable = false)
    @Builder.Default
    private Boolean requireApprovalForAdjustment = true;

    @Column(name = "auto_checkout_hours")
    private Integer autoCheckoutHours;

    @Column(name = "late_calculation_enabled", nullable = false)
    @Builder.Default
    private Boolean lateCalculationEnabled = true;

    @Column(name = "early_departure_calculation_enabled", nullable = false)
    @Builder.Default
    private Boolean earlyDepartureCalculationEnabled = true;

    @Column(name = "half_day_threshold_minutes", nullable = false)
    @Builder.Default
    private Integer halfDayThresholdMinutes = 240;

    @Column(name = "absent_threshold_minutes", nullable = false)
    @Builder.Default
    private Integer absentThresholdMinutes = 120;

    @Column(name = "rounding_strategy", length = 30)
    @Builder.Default
    private String roundingStrategy = "NONE";

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
