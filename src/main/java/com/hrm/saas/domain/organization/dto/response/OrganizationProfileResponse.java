package com.hrm.saas.domain.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationProfileResponse {
    private UUID id;
    private UUID tenantId;
    private String legalName;
    private String displayName;
    private String registrationNumber;
    private String taxId;
    private String industry;
    private String website;
    private String email;
    private String phone;
    private String logoUrl;
    private String addressLine1;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private Integer fiscalYearStartMonth;
    private String defaultTimezone;
    private String defaultCurrency;
    private Instant updatedAt;
}
