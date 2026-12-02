package com.hrm.saas.domain.organization.controller;

import com.hrm.saas.common.constants.ApiRoutes;
import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.organization.dto.request.*;
import com.hrm.saas.domain.organization.dto.response.*;
import com.hrm.saas.domain.organization.service.OrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiRoutes.Organization.BASE)
@RequiredArgsConstructor
@Tag(name = "Organization Management", description = "Company profile, branches, work locations, hierarchical departments, designations, job positions, and reporting lines")
public class OrganizationController {

    private final OrganizationService organizationService;

    // ── Organization Profile ─────────────────────────────────────

    @GetMapping(ApiRoutes.Organization.PROFILE)
    @Operation(summary = "Get organization profile for active workspace")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrganizationProfileResponse>> getProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.getOrganizationProfile(principal.getTenantId())));
    }

    @PutMapping(ApiRoutes.Organization.PROFILE)
    @Operation(summary = "Update organization profile")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<OrganizationProfileResponse>> updateProfile(
            @Valid @RequestBody OrganizationProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.updateOrganizationProfile(principal.getTenantId(), request),
                "Organization profile updated successfully"));
    }

    // ── Branches ─────────────────────────────────────────────────

    @GetMapping(ApiRoutes.Organization.BRANCHES)
    @Operation(summary = "List all branches")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> listBranches(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.listBranches(principal.getTenantId())));
    }

    @PostMapping(ApiRoutes.Organization.BRANCHES)
    @Operation(summary = "Create a new branch")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<BranchResponse>> createBranch(
            @Valid @RequestBody BranchRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                organizationService.createBranch(principal.getTenantId(), request),
                "Branch created successfully"));
    }

    @PutMapping(ApiRoutes.Organization.BRANCHES + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Update branch")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<BranchResponse>> updateBranch(
            @PathVariable UUID id,
            @Valid @RequestBody BranchRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.updateBranch(principal.getTenantId(), id, request),
                "Branch updated successfully"));
    }

    @DeleteMapping(ApiRoutes.Organization.BRANCHES + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Delete branch")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<Void>> deleteBranch(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.deleteBranch(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Branch deleted successfully"));
    }

    // ── Work Locations ───────────────────────────────────────────

    @GetMapping(ApiRoutes.Organization.LOCATIONS)
    @Operation(summary = "List all work locations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<WorkLocationResponse>>> listLocations(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.listWorkLocations(principal.getTenantId())));
    }

    @PostMapping(ApiRoutes.Organization.LOCATIONS)
    @Operation(summary = "Create work location")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<WorkLocationResponse>> createLocation(
            @Valid @RequestBody WorkLocationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                organizationService.createWorkLocation(principal.getTenantId(), request),
                "Work location created successfully"));
    }

    @PutMapping(ApiRoutes.Organization.LOCATIONS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Update work location")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<WorkLocationResponse>> updateLocation(
            @PathVariable UUID id,
            @Valid @RequestBody WorkLocationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.updateWorkLocation(principal.getTenantId(), id, request),
                "Work location updated successfully"));
    }

    @DeleteMapping(ApiRoutes.Organization.LOCATIONS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Delete work location")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.deleteWorkLocation(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Work location deleted successfully"));
    }

    // ── Departments & Hierarchy ──────────────────────────────────

    @GetMapping(ApiRoutes.Organization.DEPARTMENTS)
    @Operation(summary = "List all departments (flat)")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> listDepartments(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.listDepartments(principal.getTenantId())));
    }

    @GetMapping(ApiRoutes.Organization.DEPARTMENTS_TREE)
    @Operation(summary = "Get hierarchical department tree")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getDepartmentTree(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.getDepartmentTree(principal.getTenantId())));
    }

    @PostMapping(ApiRoutes.Organization.DEPARTMENTS)
    @Operation(summary = "Create department")
    @PreAuthorize("(hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')) and @entitlement.checkLimit('MAX_DEPARTMENTS', 1)")
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
            @Valid @RequestBody DepartmentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                organizationService.createDepartment(principal.getTenantId(), request),
                "Department created successfully"));
    }

    @PutMapping(ApiRoutes.Organization.DEPARTMENTS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Update department")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> updateDepartment(
            @PathVariable UUID id,
            @Valid @RequestBody DepartmentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.updateDepartment(principal.getTenantId(), id, request),
                "Department updated successfully"));
    }

    @DeleteMapping(ApiRoutes.Organization.DEPARTMENTS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Delete department")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.deleteDepartment(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Department deleted successfully"));
    }

    // ── Designations ─────────────────────────────────────────────

    @GetMapping(ApiRoutes.Organization.DESIGNATIONS)
    @Operation(summary = "List all designations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DesignationResponse>>> listDesignations(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.listDesignations(principal.getTenantId())));
    }

    @PostMapping(ApiRoutes.Organization.DESIGNATIONS)
    @Operation(summary = "Create designation")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<DesignationResponse>> createDesignation(
            @Valid @RequestBody DesignationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                organizationService.createDesignation(principal.getTenantId(), request),
                "Designation created successfully"));
    }

    @PutMapping(ApiRoutes.Organization.DESIGNATIONS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Update designation")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<DesignationResponse>> updateDesignation(
            @PathVariable UUID id,
            @Valid @RequestBody DesignationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.updateDesignation(principal.getTenantId(), id, request),
                "Designation updated successfully"));
    }

    @DeleteMapping(ApiRoutes.Organization.DESIGNATIONS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Delete designation")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<Void>> deleteDesignation(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.deleteDesignation(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Designation deleted successfully"));
    }

    // ── Job Positions ────────────────────────────────────────────

    @GetMapping(ApiRoutes.Organization.POSITIONS)
    @Operation(summary = "List all job positions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<JobPositionResponse>>> listPositions(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.listJobPositions(principal.getTenantId())));
    }

    @PostMapping(ApiRoutes.Organization.POSITIONS)
    @Operation(summary = "Create job position")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<JobPositionResponse>> createPosition(
            @Valid @RequestBody JobPositionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                organizationService.createJobPosition(principal.getTenantId(), request),
                "Job position created successfully"));
    }

    @PutMapping(ApiRoutes.Organization.POSITIONS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Update job position")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<JobPositionResponse>> updatePosition(
            @PathVariable UUID id,
            @Valid @RequestBody JobPositionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.updateJobPosition(principal.getTenantId(), id, request),
                "Job position updated successfully"));
    }

    @DeleteMapping(ApiRoutes.Organization.POSITIONS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Delete job position")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<Void>> deletePosition(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.deleteJobPosition(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Job position deleted successfully"));
    }

    // ── Reporting Relationships ──────────────────────────────────

    @GetMapping(ApiRoutes.Organization.REPORTING_RELATIONSHIPS)
    @Operation(summary = "List all reporting relationships")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ReportingRelationshipResponse>>> listReportingRelationships(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.listReportingRelationships(principal.getTenantId())));
    }

    @PostMapping(ApiRoutes.Organization.REPORTING_RELATIONSHIPS)
    @Operation(summary = "Create reporting relationship")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<ReportingRelationshipResponse>> createReportingRelationship(
            @Valid @RequestBody ReportingRelationshipRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                organizationService.createReportingRelationship(principal.getTenantId(), request),
                "Reporting relationship created successfully"));
    }

    @DeleteMapping(ApiRoutes.Organization.REPORTING_RELATIONSHIPS + ApiRoutes.Organization.BY_ID)
    @Operation(summary = "Delete reporting relationship")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update')")
    public ResponseEntity<ApiResponse<Void>> deleteReportingRelationship(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.deleteReportingRelationship(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Reporting relationship deleted successfully"));
    }

    // ── Full Organization Structure ──────────────────────────────

    @GetMapping(ApiRoutes.Organization.STRUCTURE)
    @Operation(summary = "Get unified organization structure")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrganizationStructureResponse>> getStructure(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                organizationService.getOrganizationStructure(principal.getTenantId())));
    }
}
