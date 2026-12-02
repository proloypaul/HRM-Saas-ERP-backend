package com.hrm.saas.domain.organization.dto.response;

import com.hrm.saas.domain.organization.enums.EmploymentType;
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
public class JobPositionResponse {
    private UUID id;
    private UUID departmentId;
    private String departmentName;
    private UUID designationId;
    private String designationTitle;
    private UUID branchId;
    private String branchName;
    private UUID workLocationId;
    private String workLocationName;
    private String code;
    private String title;
    private Integer headcountBudget;
    private Integer filledCount;
    private EmploymentType employmentType;
    private Boolean isActive;
    private Instant createdAt;
}
