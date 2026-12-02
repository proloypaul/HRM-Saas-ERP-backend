package com.hrm.saas.domain.organization.dto.request;

import com.hrm.saas.domain.organization.enums.BranchType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchRequest {
    @NotBlank(message = "Branch code is required")
    private String code;

    @NotBlank(message = "Branch name is required")
    private String name;

    private BranchType branchType;

    @Email(message = "Invalid email format")
    private String email;

    private String phone;
    private String addressLine1;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String timezone;
    private Boolean isHeadquarters;
    private Boolean isActive;
}
