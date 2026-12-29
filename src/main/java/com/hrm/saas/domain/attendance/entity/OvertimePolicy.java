package com.hrm.saas.domain.attendance.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.attendance.enums.OvertimeCalculationType;
import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "overtime_policies", indexes = {
    @Index(name = "idx_ot_policy_tenant", columnList = "tenant_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OvertimePolicy extends BaseEntity {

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

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_type", nullable = false, length = 20)
    @Builder.Default
    private OvertimeCalculationType calculationType = OvertimeCalculationType.DAILY;

    @Column(name = "daily_threshold_minutes", nullable = false)
    @Builder.Default
    private Integer dailyThresholdMinutes = 30;

    @Column(name = "weekly_threshold_minutes")
    private Integer weeklyThresholdMinutes;

    @Column(name = "max_daily_overtime_minutes")
    @Builder.Default
    private Integer maxDailyOvertimeMinutes = 240;

    @Column(name = "max_weekly_overtime_minutes")
    private Integer maxWeeklyOvertimeMinutes;

    @Column(name = "rounding_increment_minutes", nullable = false)
    @Builder.Default
    private Integer roundingIncrementMinutes = 15;

    @Column(name = "rounding_mode", length = 20)
    @Builder.Default
    private String roundingMode = "FLOOR";

    @Column(name = "is_approval_required", nullable = false)
    @Builder.Default
    private Boolean isApprovalRequired = false;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
