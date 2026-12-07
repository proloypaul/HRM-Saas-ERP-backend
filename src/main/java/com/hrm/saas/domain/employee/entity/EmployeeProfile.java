package com.hrm.saas.domain.employee.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.employee.enums.Gender;
import com.hrm.saas.domain.employee.enums.MaritalStatus;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "employee_profiles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_employee_profiles_emp", columnNames = {"employee_id"})
        },
        indexes = {
                @Index(name = "idx_employee_profiles_tenant", columnList = "tenant_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeProfile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 30)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "marital_status", length = 30)
    private MaritalStatus maritalStatus;

    @Column(name = "nationality", length = 80)
    private String nationality;

    @Column(name = "blood_group", length = 10)
    private String bloodGroup;

    @Column(name = "national_id_number", length = 80)
    private String nationalIdNumber;

    @Column(name = "passport_number", length = 80)
    private String passportNumber;

    @Column(name = "tax_id_number", length = 80)
    private String taxIdNumber;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "avatar_s3_key", length = 500)
    private String avatarS3Key;

    @Column(name = "bio", length = 1000)
    private String bio;
}
