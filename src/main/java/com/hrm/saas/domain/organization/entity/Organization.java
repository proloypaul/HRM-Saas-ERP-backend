package com.hrm.saas.domain.organization.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "organizations", uniqueConstraints = {
                @UniqueConstraint(name = "uq_organizations_tenant", columnNames = { "tenant_id" })
}, indexes = {
                @Index(name = "idx_organizations_tenant", columnList = "tenant_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization extends BaseEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        @Column(name = "id", updatable = false, nullable = false)
        private UUID id;

        @OneToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "tenant_id", nullable = false, unique = true)
        private Tenant tenant;

        @Column(name = "legal_name", nullable = false, length = 150)
        private String legalName;

        @Column(name = "display_name", nullable = false, length = 150)
        private String displayName;

        @Column(name = "registration_number", length = 80)
        private String registrationNumber;

        @Column(name = "tax_id", length = 80)
        private String taxId;

        @Column(name = "industry", length = 100)
        private String industry;

        @Column(name = "website", length = 200)
        private String website;

        @Column(name = "email", length = 150)
        private String email;

        @Column(name = "phone", length = 30)
        private String phone;

        @Column(name = "logo_url", length = 500)
        private String logoUrl;

        @Column(name = "address_line1", length = 255)
        private String addressLine1;

        @Column(name = "city", length = 100)
        private String city;

        @Column(name = "state", length = 100)
        private String state;

        @Column(name = "country", length = 100)
        private String country;

        @Column(name = "postal_code", length = 30)
        private String postalCode;

        @Column(name = "fiscal_year_start_month", nullable = false)
        @Builder.Default
        private Integer fiscalYearStartMonth = 1;

        @Column(name = "default_timezone", nullable = false, length = 60)
        @Builder.Default
        private String defaultTimezone = "UTC";

        @Column(name = "default_currency", nullable = false, length = 10)
        @Builder.Default
        private String defaultCurrency = "BDT";
}
