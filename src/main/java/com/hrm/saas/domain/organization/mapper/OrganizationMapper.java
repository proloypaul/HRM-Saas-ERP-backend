package com.hrm.saas.domain.organization.mapper;

import com.hrm.saas.domain.organization.dto.request.*;
import com.hrm.saas.domain.organization.dto.response.*;
import com.hrm.saas.domain.organization.entity.*;
import com.hrm.saas.domain.organization.enums.BranchType;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import com.hrm.saas.domain.organization.enums.ReportingRelationshipType;
import com.hrm.saas.domain.organization.enums.WorkLocationType;
import com.hrm.saas.domain.tenant.entity.Tenant;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class OrganizationMapper {

    // ── Organization Profile ─────────────────────────────────────

    public void updateOrganizationFromRequest(Organization org, OrganizationProfileRequest request) {
        org.setLegalName(request.getLegalName().trim());
        org.setDisplayName(request.getDisplayName().trim());
        org.setRegistrationNumber(request.getRegistrationNumber());
        org.setTaxId(request.getTaxId());
        org.setIndustry(request.getIndustry());
        org.setWebsite(request.getWebsite());
        org.setEmail(request.getEmail());
        org.setPhone(request.getPhone());
        org.setLogoUrl(request.getLogoUrl());
        org.setAddressLine1(request.getAddressLine1());
        org.setCity(request.getCity());
        org.setState(request.getState());
        org.setCountry(request.getCountry());
        org.setPostalCode(request.getPostalCode());
        if (request.getFiscalYearStartMonth() != null) {
            org.setFiscalYearStartMonth(request.getFiscalYearStartMonth());
        }
        if (request.getDefaultTimezone() != null) {
            org.setDefaultTimezone(request.getDefaultTimezone());
        }
        if (request.getDefaultCurrency() != null) {
            org.setDefaultCurrency(request.getDefaultCurrency());
        }
    }

    public OrganizationProfileResponse toProfileResponse(Organization org) {
        if (org == null) return null;
        return OrganizationProfileResponse.builder()
                .id(org.getId())
                .tenantId(org.getTenant().getId())
                .legalName(org.getLegalName())
                .displayName(org.getDisplayName())
                .registrationNumber(org.getRegistrationNumber())
                .taxId(org.getTaxId())
                .industry(org.getIndustry())
                .website(org.getWebsite())
                .email(org.getEmail())
                .phone(org.getPhone())
                .logoUrl(org.getLogoUrl())
                .addressLine1(org.getAddressLine1())
                .city(org.getCity())
                .state(org.getState())
                .country(org.getCountry())
                .postalCode(org.getPostalCode())
                .fiscalYearStartMonth(org.getFiscalYearStartMonth())
                .defaultTimezone(org.getDefaultTimezone())
                .defaultCurrency(org.getDefaultCurrency())
                .updatedAt(org.getUpdatedAt())
                .build();
    }

    public BranchResponse toBranchResponse(Branch b) {
        if (b == null) return null;
        return BranchResponse.builder()
                .id(b.getId())
                .code(b.getCode())
                .name(b.getName())
                .branchType(b.getBranchType())
                .email(b.getEmail())
                .phone(b.getPhone())
                .addressLine1(b.getAddressLine1())
                .city(b.getCity())
                .state(b.getState())
                .country(b.getCountry())
                .postalCode(b.getPostalCode())
                .timezone(b.getTimezone())
                .isHeadquarters(b.getIsHeadquarters())
                .isActive(b.getIsActive())
                .createdAt(b.getCreatedAt())
                .build();
    }

    public WorkLocationResponse toWorkLocationResponse(WorkLocation wl) {
        if (wl == null) return null;
        return WorkLocationResponse.builder()
                .id(wl.getId())
                .branchId(wl.getBranch() != null ? wl.getBranch().getId() : null)
                .branchName(wl.getBranch() != null ? wl.getBranch().getName() : null)
                .code(wl.getCode())
                .name(wl.getName())
                .locationType(wl.getLocationType())
                .addressLine1(wl.getAddressLine1())
                .city(wl.getCity())
                .country(wl.getCountry())
                .latitude(wl.getLatitude())
                .longitude(wl.getLongitude())
                .geofenceRadiusMeters(wl.getGeofenceRadiusMeters())
                .isActive(wl.getIsActive())
                .createdAt(wl.getCreatedAt())
                .build();
    }

    public DepartmentResponse toDepartmentResponse(Department d) {
        if (d == null) return null;
        return DepartmentResponse.builder()
                .id(d.getId())
                .branchId(d.getBranch() != null ? d.getBranch().getId() : null)
                .branchName(d.getBranch() != null ? d.getBranch().getName() : null)
                .parentDepartmentId(d.getParentDepartment() != null ? d.getParentDepartment().getId() : null)
                .parentDepartmentName(d.getParentDepartment() != null ? d.getParentDepartment().getName() : null)
                .code(d.getCode())
                .name(d.getName())
                .description(d.getDescription())
                .costCenterCode(d.getCostCenterCode())
                .headEmployeeId(d.getHeadEmployeeId())
                .isActive(d.getIsActive())
                .createdAt(d.getCreatedAt())
                .children(new ArrayList<>())
                .build();
    }

    public DesignationResponse toDesignationResponse(Designation des) {
        if (des == null) return null;
        return DesignationResponse.builder()
                .id(des.getId())
                .code(des.getCode())
                .title(des.getTitle())
                .level(des.getLevel())
                .gradeBand(des.getGradeBand())
                .description(des.getDescription())
                .isActive(des.getIsActive())
                .createdAt(des.getCreatedAt())
                .build();
    }

    public JobPositionResponse toJobPositionResponse(JobPosition jp) {
        if (jp == null) return null;
        return JobPositionResponse.builder()
                .id(jp.getId())
                .departmentId(jp.getDepartment().getId())
                .departmentName(jp.getDepartment().getName())
                .designationId(jp.getDesignation().getId())
                .designationTitle(jp.getDesignation().getTitle())
                .branchId(jp.getBranch() != null ? jp.getBranch().getId() : null)
                .branchName(jp.getBranch() != null ? jp.getBranch().getName() : null)
                .workLocationId(jp.getWorkLocation() != null ? jp.getWorkLocation().getId() : null)
                .workLocationName(jp.getWorkLocation() != null ? jp.getWorkLocation().getName() : null)
                .code(jp.getCode())
                .title(jp.getTitle())
                .headcountBudget(jp.getHeadcountBudget())
                .filledCount(jp.getFilledCount())
                .employmentType(jp.getEmploymentType())
                .isActive(jp.getIsActive())
                .createdAt(jp.getCreatedAt())
                .build();
    }

    public ReportingRelationshipResponse toReportingResponse(ReportingRelationship rr) {
        if (rr == null) return null;
        return ReportingRelationshipResponse.builder()
                .id(rr.getId())
                .positionId(rr.getPosition().getId())
                .positionTitle(rr.getPosition().getTitle())
                .reportsToPositionId(rr.getReportsToPosition().getId())
                .reportsToPositionTitle(rr.getReportsToPosition().getTitle())
                .relationshipType(rr.getRelationshipType())
                .isActive(rr.getIsActive())
                .createdAt(rr.getCreatedAt())
                .build();
    }

    // ── toEntity / updateEntity helpers ──────────────────────────

    public Branch toBranchEntity(Tenant tenant, BranchRequest request, String normalizedCode) {
        return Branch.builder()
                .tenant(tenant)
                .code(normalizedCode)
                .name(request.getName().trim())
                .branchType(request.getBranchType() != null ? request.getBranchType() : BranchType.REGIONAL)
                .email(request.getEmail())
                .phone(request.getPhone())
                .addressLine1(request.getAddressLine1())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .isHeadquarters(Boolean.TRUE.equals(request.getIsHeadquarters()))
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
    }

    public void updateBranchFromRequest(Branch branch, BranchRequest request, String normalizedCode) {
        branch.setCode(normalizedCode);
        branch.setName(request.getName().trim());
        if (request.getBranchType() != null) branch.setBranchType(request.getBranchType());
        branch.setEmail(request.getEmail());
        branch.setPhone(request.getPhone());
        branch.setAddressLine1(request.getAddressLine1());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setCountry(request.getCountry());
        branch.setPostalCode(request.getPostalCode());
        if (request.getTimezone() != null) branch.setTimezone(request.getTimezone());
        if (request.getIsHeadquarters() != null) branch.setIsHeadquarters(request.getIsHeadquarters());
        if (request.getIsActive() != null) branch.setIsActive(request.getIsActive());
    }

    public WorkLocation toWorkLocationEntity(Tenant tenant, Branch branch, WorkLocationRequest request, String normalizedCode) {
        return WorkLocation.builder()
                .tenant(tenant)
                .branch(branch)
                .code(normalizedCode)
                .name(request.getName().trim())
                .locationType(request.getLocationType() != null ? request.getLocationType() : WorkLocationType.ON_SITE)
                .addressLine1(request.getAddressLine1())
                .city(request.getCity())
                .country(request.getCountry())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .geofenceRadiusMeters(request.getGeofenceRadiusMeters())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
    }

    public void updateWorkLocationFromRequest(WorkLocation location, Branch branch, WorkLocationRequest request, String normalizedCode) {
        location.setBranch(branch);
        location.setCode(normalizedCode);
        location.setName(request.getName().trim());
        if (request.getLocationType() != null) location.setLocationType(request.getLocationType());
        location.setAddressLine1(request.getAddressLine1());
        location.setCity(request.getCity());
        location.setCountry(request.getCountry());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setGeofenceRadiusMeters(request.getGeofenceRadiusMeters());
        if (request.getIsActive() != null) location.setIsActive(request.getIsActive());
    }

    public Department toDepartmentEntity(Tenant tenant, Branch branch, Department parent, DepartmentRequest request, String normalizedCode) {
        return Department.builder()
                .tenant(tenant)
                .branch(branch)
                .parentDepartment(parent)
                .code(normalizedCode)
                .name(request.getName().trim())
                .description(request.getDescription())
                .costCenterCode(request.getCostCenterCode())
                .headEmployeeId(request.getHeadEmployeeId())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
    }

    public void updateDepartmentFromRequest(Department dept, Branch branch, Department parent, DepartmentRequest request, String normalizedCode) {
        dept.setBranch(branch);
        dept.setParentDepartment(parent);
        dept.setCode(normalizedCode);
        dept.setName(request.getName().trim());
        dept.setDescription(request.getDescription());
        dept.setCostCenterCode(request.getCostCenterCode());
        dept.setHeadEmployeeId(request.getHeadEmployeeId());
        if (request.getIsActive() != null) dept.setIsActive(request.getIsActive());
    }

    public Designation toDesignationEntity(Tenant tenant, DesignationRequest request, String normalizedCode) {
        return Designation.builder()
                .tenant(tenant)
                .code(normalizedCode)
                .title(request.getTitle().trim())
                .level(request.getLevel() != null ? request.getLevel() : 1)
                .gradeBand(request.getGradeBand())
                .description(request.getDescription())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
    }

    public void updateDesignationFromRequest(Designation des, DesignationRequest request, String normalizedCode) {
        des.setCode(normalizedCode);
        des.setTitle(request.getTitle().trim());
        if (request.getLevel() != null) des.setLevel(request.getLevel());
        des.setGradeBand(request.getGradeBand());
        des.setDescription(request.getDescription());
        if (request.getIsActive() != null) des.setIsActive(request.getIsActive());
    }

    public JobPosition toJobPositionEntity(Tenant tenant, Department dept, Designation des, Branch branch, WorkLocation location, JobPositionRequest request, String normalizedCode) {
        return JobPosition.builder()
                .tenant(tenant)
                .department(dept)
                .designation(des)
                .branch(branch)
                .workLocation(location)
                .code(normalizedCode)
                .title(request.getTitle().trim())
                .headcountBudget(request.getHeadcountBudget() != null ? request.getHeadcountBudget() : 1)
                .filledCount(0)
                .employmentType(request.getEmploymentType() != null ? request.getEmploymentType() : EmploymentType.FULL_TIME)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
    }

    public void updateJobPositionFromRequest(JobPosition jp, Department dept, Designation des, Branch branch, WorkLocation location, JobPositionRequest request, String normalizedCode) {
        jp.setDepartment(dept);
        jp.setDesignation(des);
        jp.setBranch(branch);
        jp.setWorkLocation(location);
        jp.setCode(normalizedCode);
        jp.setTitle(request.getTitle().trim());
        if (request.getHeadcountBudget() != null) jp.setHeadcountBudget(request.getHeadcountBudget());
        if (request.getEmploymentType() != null) jp.setEmploymentType(request.getEmploymentType());
        if (request.getIsActive() != null) jp.setIsActive(request.getIsActive());
    }

    public ReportingRelationship toReportingEntity(Tenant tenant, JobPosition position, JobPosition reportsTo, ReportingRelationshipType type) {
        return ReportingRelationship.builder()
                .tenant(tenant)
                .position(position)
                .reportsToPosition(reportsTo)
                .relationshipType(type)
                .isActive(true)
                .build();
    }
}
