package com.hrm.saas.domain.organization.dto.request;

import com.hrm.saas.domain.organization.enums.WorkLocationType;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkLocationRequest {
    private UUID branchId;

    @NotBlank(message = "Location code is required")
    private String code;

    @NotBlank(message = "Location name is required")
    private String name;

    private WorkLocationType locationType;
    private String addressLine1;
    private String city;
    private String country;
    private Double latitude;
    private Double longitude;
    private Integer geofenceRadiusMeters;
    private Boolean isActive;
}
