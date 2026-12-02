package com.hrm.saas.domain.organization.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationProfileRequest {
    @NotBlank(message = "Legal name is required")
    private String legalName;

    @NotBlank(message = "Display name is required")
    private String displayName;

    private String registrationNumber;
    private String taxId;
    private String industry;
    private String website;

    @Email(message = "Invalid email format")
    private String email;

    private String phone;
    private String logoUrl;
    private String addressLine1;
    private String city;
    private String state;
    private String country;
    private String postalCode;

    @Min(1)
    @Max(12)
    private Integer fiscalYearStartMonth;

    private String defaultTimezone;
    private String defaultCurrency;
}
