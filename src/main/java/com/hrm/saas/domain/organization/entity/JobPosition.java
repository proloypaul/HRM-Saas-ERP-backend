package com.hrm.saas.domain.organization.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(
        name = "job_positions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_job_positions_tenant_code", columnNames = {"tenant_id", "code"})
        },
        indexes = {
                @Index(name = "idx_job_positions_tenant", columnList = "tenant_id"),
                @Index(name = "idx_job_positions_department", columnList = "department_id"),
                @Index(name = "idx_job_positions_designation", columnList = "designation_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPosition extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "designation_id", nullable = false)
    private Designation designation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_location_id")
    private WorkLocation workLocation;

    @Column(name = "code", nullable = false, length = 40)
    private String code;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "headcount_budget", nullable = false)
    @Builder.Default
    private Integer headcountBudget = 1;

    @Column(name = "filled_count", nullable = false)
    @Builder.Default
    private Integer filledCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 30)
    @Builder.Default
    private EmploymentType employmentType = EmploymentType.FULL_TIME;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
