package com.hrm.saas.domain.attendance.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendance_calculation_snapshots", indexes = {
    @Index(name = "idx_att_snapshot_record", columnList = "tenant_id, attendance_record_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceCalculationSnapshot extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_record_id", nullable = false)
    private AttendanceRecord attendanceRecord;

    @Column(name = "shift_version")
    private Integer shiftVersion;

    @Column(name = "tenant_timezone", nullable = false, length = 64)
    private String tenantTimezone;

    @Column(name = "scheduled_start")
    private Instant scheduledStart;

    @Column(name = "scheduled_end")
    private Instant scheduledEnd;

    @Column(name = "standard_work_minutes", nullable = false)
    private Integer standardWorkMinutes;

    @Column(name = "applied_grace_in_minutes", nullable = false)
    private Integer appliedGraceInMinutes;

    @Column(name = "applied_grace_out_minutes", nullable = false)
    private Integer appliedGraceOutMinutes;

    @Column(name = "calculation_version", nullable = false)
    private Integer calculationVersion;

    @Column(name = "calculation_inputs", columnDefinition = "TEXT")
    private String calculationInputs;

    @Column(name = "calculation_results", columnDefinition = "TEXT")
    private String calculationResults;

    @Column(name = "calculated_at", nullable = false)
    private Instant calculatedAt;
}
