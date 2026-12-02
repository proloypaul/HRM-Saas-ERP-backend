package com.hrm.saas.domain.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationStructureResponse {
    private OrganizationProfileResponse profile;
    private List<BranchResponse> branches;
    private List<WorkLocationResponse> locations;
    private List<DepartmentResponse> departmentTree;
    private List<DesignationResponse> designations;
    private List<JobPositionResponse> positions;
    private List<ReportingRelationshipResponse> reportingRelationships;
}
