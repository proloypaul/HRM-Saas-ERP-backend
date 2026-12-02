package com.hrm.saas.domain.organization.dto.response;

import com.hrm.saas.domain.organization.enums.ReportingRelationshipType;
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
public class ReportingRelationshipResponse {
    private UUID id;
    private UUID positionId;
    private String positionTitle;
    private UUID reportsToPositionId;
    private String reportsToPositionTitle;
    private ReportingRelationshipType relationshipType;
    private Boolean isActive;
    private Instant createdAt;
}
