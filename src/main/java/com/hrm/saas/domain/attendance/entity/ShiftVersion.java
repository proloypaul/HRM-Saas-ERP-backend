package com.hrm.saas.domain.attendance.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "shift_versions", indexes = {
    @Index(name = "idx_shift_version_shift", columnList = "tenant_id, shift_id, version_number")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftVersion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", nullable = false)
    private Shift shift;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "is_overnight", nullable = false)
    private Boolean isOvernight;

    @Column(name = "break_minutes", nullable = false)
    private Integer breakMinutes;

    @Column(name = "grace_in_minutes", nullable = false)
    private Integer graceInMinutes;

    @Column(name = "grace_out_minutes", nullable = false)
    private Integer graceOutMinutes;

    @Column(name = "standard_work_minutes", nullable = false)
    private Integer standardWorkMinutes;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;
}
