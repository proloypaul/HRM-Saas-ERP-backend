package com.hrm.saas.domain.organization.service;

import com.hrm.saas.domain.organization.dto.request.*;
import com.hrm.saas.domain.organization.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface OrganizationService {

    // 1. Organization Profile
    OrganizationProfileResponse getOrganizationProfile(UUID tenantId);
    OrganizationProfileResponse updateOrganizationProfile(UUID tenantId, OrganizationProfileRequest request);

    // 2. Branches
    List<BranchResponse> listBranches(UUID tenantId);
    BranchResponse createBranch(UUID tenantId, BranchRequest request);
    BranchResponse updateBranch(UUID tenantId, UUID branchId, BranchRequest request);
    void deleteBranch(UUID tenantId, UUID branchId);

    // 3. Work Locations
    List<WorkLocationResponse> listWorkLocations(UUID tenantId);
    WorkLocationResponse createWorkLocation(UUID tenantId, WorkLocationRequest request);
    WorkLocationResponse updateWorkLocation(UUID tenantId, UUID locationId, WorkLocationRequest request);
    void deleteWorkLocation(UUID tenantId, UUID locationId);

    // 4. Departments & Hierarchy
    List<DepartmentResponse> listDepartments(UUID tenantId);
    List<DepartmentResponse> getDepartmentTree(UUID tenantId);
    DepartmentResponse createDepartment(UUID tenantId, DepartmentRequest request);
    DepartmentResponse updateDepartment(UUID tenantId, UUID departmentId, DepartmentRequest request);
    void deleteDepartment(UUID tenantId, UUID departmentId);

    // 5. Designations
    List<DesignationResponse> listDesignations(UUID tenantId);
    DesignationResponse createDesignation(UUID tenantId, DesignationRequest request);
    DesignationResponse updateDesignation(UUID tenantId, UUID designationId, DesignationRequest request);
    void deleteDesignation(UUID tenantId, UUID designationId);

    // 6. Job Positions
    List<JobPositionResponse> listJobPositions(UUID tenantId);
    JobPositionResponse createJobPosition(UUID tenantId, JobPositionRequest request);
    JobPositionResponse updateJobPosition(UUID tenantId, UUID positionId, JobPositionRequest request);
    void deleteJobPosition(UUID tenantId, UUID positionId);

    // 7. Reporting Relationships
    List<ReportingRelationshipResponse> listReportingRelationships(UUID tenantId);
    ReportingRelationshipResponse createReportingRelationship(UUID tenantId, ReportingRelationshipRequest request);
    void deleteReportingRelationship(UUID tenantId, UUID relationshipId);

    // 8. Full Organization Structure
    OrganizationStructureResponse getOrganizationStructure(UUID tenantId);
}
