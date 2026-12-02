package com.hrm.saas.domain.organization.dto.response;

import com.hrm.saas.domain.organization.enums.BranchType;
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
public class BranchResponse {
    private UUID id;
    private String code;
    private String name;
    private BranchType branchType;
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
    private Instant createdAt;
}
