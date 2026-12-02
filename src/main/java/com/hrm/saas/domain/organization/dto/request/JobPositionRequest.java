package com.hrm.saas.domain.organization.dto.request;

import com.hrm.saas.domain.organization.enums.EmploymentType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPositionRequest {
    @NotNull(message = "Department ID is required")
    private UUID departmentId;

    @NotNull(message = "Designation ID is required")
    private UUID designationId;

    private UUID branchId;
    private UUID workLocationId;

    @NotBlank(message = "Position code is required")
    private String code;

    @NotBlank(message = "Position title is required")
    private String title;

    @Min(1)
    private Integer headcountBudget;

    private EmploymentType employmentType;
    private Boolean isActive;
}
