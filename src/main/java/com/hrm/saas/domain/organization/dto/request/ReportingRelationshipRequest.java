package com.hrm.saas.domain.organization.dto.request;

import com.hrm.saas.domain.organization.enums.ReportingRelationshipType;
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
public class ReportingRelationshipRequest {
    @NotNull(message = "Position ID is required")
    private UUID positionId;

    @NotNull(message = "Reports-to Position ID is required")
    private UUID reportsToPositionId;

    private ReportingRelationshipType relationshipType;
}
