package com.hrm.saas.domain.attendance.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.attendance.enums.AttendancePeriodStatus;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendance_periods", uniqueConstraints = {
    @UniqueConstraint(name = "uq_att_period_tenant_month", columnNames = {"tenant_id", "period_year", "period_month"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendancePeriod extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(name = "period_month", nullable = false)
    private Integer periodMonth;

    @Column(name = "period_year", nullable = false)
    private Integer periodYear;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AttendancePeriodStatus status = AttendancePeriodStatus.OPEN;

    @Column(name = "locked_at")
    private Instant lockedAt;

    @Column(name = "locked_by_user_id")
    private UUID lockedByUserId;

    @Column(name = "unlocked_at")
    private Instant unlockedAt;
}
