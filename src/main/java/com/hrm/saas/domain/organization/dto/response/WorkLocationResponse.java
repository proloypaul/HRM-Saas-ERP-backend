package com.hrm.saas.domain.organization.dto.response;

import com.hrm.saas.domain.organization.enums.WorkLocationType;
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
public class WorkLocationResponse {
    private UUID id;
    private UUID branchId;
    private String branchName;
    private String code;
    private String name;
    private WorkLocationType locationType;
    private String addressLine1;
    private String city;
    private String country;
    private Double latitude;
    private Double longitude;
    private Integer geofenceRadiusMeters;
    private Boolean isActive;
    private Instant createdAt;
}
