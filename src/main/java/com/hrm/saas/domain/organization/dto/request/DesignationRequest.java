package com.hrm.saas.domain.organization.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DesignationRequest {
    @NotBlank(message = "Designation code is required")
    private String code;

    @NotBlank(message = "Designation title is required")
    private String title;

    private Integer level;
    private String gradeBand;
    private String description;
    private Boolean isActive;
}
