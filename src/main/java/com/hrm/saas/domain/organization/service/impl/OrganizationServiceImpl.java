package com.hrm.saas.domain.organization.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.organization.dto.request.*;
import com.hrm.saas.domain.organization.dto.response.*;
import com.hrm.saas.domain.organization.entity.*;
import com.hrm.saas.domain.organization.enums.ReportingRelationshipType;
import com.hrm.saas.domain.organization.mapper.OrganizationMapper;
import com.hrm.saas.domain.organization.repository.*;
import com.hrm.saas.domain.organization.service.OrganizationService;
import com.hrm.saas.domain.subscription.constant.FeatureCodes;
import com.hrm.saas.domain.subscription.service.EntitlementService;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final BranchRepository branchRepository;
    private final WorkLocationRepository workLocationRepository;
    private final DepartmentRepository departmentRepository;
    private final DesignationRepository designationRepository;
    private final JobPositionRepository jobPositionRepository;
    private final ReportingRelationshipRepository reportingRelationshipRepository;
    private final TenantRepository tenantRepository;
    private final OrganizationMapper organizationMapper;
    private final EntitlementService entitlementService;
    private final UsageTrackingService usageTrackingService;

    private Tenant getTenantOrThrow(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new AppException("Tenant workspace not found", HttpStatus.NOT_FOUND));
    }

    // ─────────────────────────────────────────────────────────────
    // 1. Organization Profile
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public OrganizationProfileResponse getOrganizationProfile(UUID tenantId) {
        Organization org = organizationRepository.findByTenantIdAndIsDeletedFalse(tenantId)
                .orElseGet(() -> {
                    Tenant tenant = getTenantOrThrow(tenantId);
                    Organization created = Organization.builder()
                            .tenant(tenant)
                            .legalName(tenant.getLegalName() != null ? tenant.getLegalName() : tenant.getName())
                            .displayName(tenant.getName())
                            .email(tenant.getCompanyEmail())
                            .phone(tenant.getPhone())
                            .defaultTimezone(tenant.getTimezone() != null ? tenant.getTimezone() : "UTC")
                            .defaultCurrency(tenant.getCurrency() != null ? tenant.getCurrency() : "BDT")
                            .fiscalYearStartMonth(1)
                            .build();
                    return organizationRepository.save(created);
                });
        return organizationMapper.toProfileResponse(org);
    }

    @Override
    @Transactional
    public OrganizationProfileResponse updateOrganizationProfile(UUID tenantId, OrganizationProfileRequest request) {
        Organization org = organizationRepository.findByTenantIdAndIsDeletedFalse(tenantId)
                .orElseGet(() -> {
                    Tenant tenant = getTenantOrThrow(tenantId);
                    return Organization.builder().tenant(tenant).build();
                });

        organizationMapper.updateOrganizationFromRequest(org, request);
        return organizationMapper.toProfileResponse(organizationRepository.save(org));
    }

    // ─────────────────────────────────────────────────────────────
    // 2. Branches
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> listBranches(UUID tenantId) {
        return branchRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId)
                .stream().map(organizationMapper::toBranchResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BranchResponse createBranch(UUID tenantId, BranchRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (branchRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Branch with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        Branch branch = organizationMapper.toBranchEntity(tenant, request, code);
        return organizationMapper.toBranchResponse(branchRepository.save(branch));
    }

    @Override
    @Transactional
    public BranchResponse updateBranch(UUID tenantId, UUID branchId, BranchRequest request) {
        Branch branch = branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)
                .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND));

        String code = request.getCode().trim().toUpperCase();
        if (!branch.getCode().equalsIgnoreCase(code) &&
                branchRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Branch with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }

        organizationMapper.updateBranchFromRequest(branch, request, code);
        return organizationMapper.toBranchResponse(branchRepository.save(branch));
    }

    @Override
    @Transactional
    public void deleteBranch(UUID tenantId, UUID branchId) {
        Branch branch = branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)
                .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND));

        if (departmentRepository.existsByBranchIdAndIsDeletedFalse(branchId) ||
                workLocationRepository.existsByBranchIdAndIsDeletedFalse(branchId) ||
                jobPositionRepository.existsByBranchIdAndIsDeletedFalse(branchId)) {
            throw new AppException("Cannot delete branch referenced by departments, work locations, or job positions",
                    HttpStatus.CONFLICT);
        }

        branch.setIsDeleted(true);
        branch.setDeletedAt(Instant.now());
        branchRepository.save(branch);
    }

    // ─────────────────────────────────────────────────────────────
    // 3. Work Locations
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<WorkLocationResponse> listWorkLocations(UUID tenantId) {
        return workLocationRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId)
                .stream().map(organizationMapper::toWorkLocationResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public WorkLocationResponse createWorkLocation(UUID tenantId, WorkLocationRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (workLocationRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Work location with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;

        WorkLocation location = organizationMapper.toWorkLocationEntity(tenant, branch, request, code);
        return organizationMapper.toWorkLocationResponse(workLocationRepository.save(location));
    }

    @Override
    @Transactional
    public WorkLocationResponse updateWorkLocation(UUID tenantId, UUID locationId, WorkLocationRequest request) {
        WorkLocation location = workLocationRepository.findByIdAndTenantIdAndIsDeletedFalse(locationId, tenantId)
                .orElseThrow(() -> new AppException("Work location not found", HttpStatus.NOT_FOUND));

        String code = request.getCode().trim().toUpperCase();
        if (!location.getCode().equalsIgnoreCase(code) &&
                workLocationRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Work location with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }

        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;

        organizationMapper.updateWorkLocationFromRequest(location, branch, request, code);
        return organizationMapper.toWorkLocationResponse(workLocationRepository.save(location));
    }

    @Override
    @Transactional
    public void deleteWorkLocation(UUID tenantId, UUID locationId) {
        WorkLocation location = workLocationRepository.findByIdAndTenantIdAndIsDeletedFalse(locationId, tenantId)
                .orElseThrow(() -> new AppException("Work location not found", HttpStatus.NOT_FOUND));

        if (jobPositionRepository.existsByWorkLocationIdAndIsDeletedFalse(locationId)) {
            throw new AppException("Cannot delete work location referenced by job positions", HttpStatus.CONFLICT);
        }

        location.setIsDeleted(true);
        location.setDeletedAt(Instant.now());
        workLocationRepository.save(location);
    }

    // ─────────────────────────────────────────────────────────────
    // 4. Departments & Hierarchy
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> listDepartments(UUID tenantId) {
        return departmentRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId)
                .stream().map(organizationMapper::toDepartmentResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getDepartmentTree(UUID tenantId) {
        List<Department> all = departmentRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId);
        Map<UUID, DepartmentResponse> map = new LinkedHashMap<>();
        for (Department d : all) {
            map.put(d.getId(), organizationMapper.toDepartmentResponse(d));
        }

        List<DepartmentResponse> roots = new ArrayList<>();
        for (DepartmentResponse dto : map.values()) {
            if (dto.getParentDepartmentId() != null && map.containsKey(dto.getParentDepartmentId())) {
                map.get(dto.getParentDepartmentId()).getChildren().add(dto);
            } else {
                roots.add(dto);
            }
        }
        return roots;
    }

    @Override
    @Transactional
    public DepartmentResponse createDepartment(UUID tenantId, DepartmentRequest request) {
        entitlementService.validateLimit(tenantId, FeatureCodes.MAX_DEPARTMENTS, 1L);

        String code = request.getCode().trim().toUpperCase();
        String name = request.getName().trim();

        if (departmentRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Department with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }
        if (departmentRepository.existsByTenantIdAndNameIgnoreCaseAndIsDeletedFalse(tenantId, name)) {
            throw new AppException("Department with name '" + name + "' already exists", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;

        Department parent = request.getParentDepartmentId() != null
                ? departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getParentDepartmentId(), tenantId)
                        .orElseThrow(() -> new AppException("Parent department not found", HttpStatus.NOT_FOUND))
                : null;

        Department dept = organizationMapper.toDepartmentEntity(tenant, branch, parent, request, code);
        Department saved = departmentRepository.save(dept);
        usageTrackingService.recordUsage(tenantId, FeatureCodes.MAX_DEPARTMENTS,
                departmentRepository.countByTenantIdAndIsDeletedFalse(tenantId));
        return organizationMapper.toDepartmentResponse(saved);
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(UUID tenantId, UUID departmentId, DepartmentRequest request) {
        Department dept = departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(departmentId, tenantId)
                .orElseThrow(() -> new AppException("Department not found", HttpStatus.NOT_FOUND));

        String code = request.getCode().trim().toUpperCase();
        String name = request.getName().trim();

        if (!dept.getCode().equalsIgnoreCase(code) &&
                departmentRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Department with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }
        if (!dept.getName().equalsIgnoreCase(name) &&
                departmentRepository.existsByTenantIdAndNameIgnoreCaseAndIsDeletedFalse(tenantId, name)) {
            throw new AppException("Department with name '" + name + "' already exists", HttpStatus.CONFLICT);
        }

        Department parent = null;
        if (request.getParentDepartmentId() != null) {
            if (request.getParentDepartmentId().equals(departmentId)) {
                throw new AppException("A department cannot be its own parent", HttpStatus.BAD_REQUEST);
            }
            parent = departmentRepository
                    .findByIdAndTenantIdAndIsDeletedFalse(request.getParentDepartmentId(), tenantId)
                    .orElseThrow(() -> new AppException("Parent department not found", HttpStatus.NOT_FOUND));

            // Circular reference check: walk up from proposed parent
            Department cursor = parent;
            Set<UUID> visited = new HashSet<>();
            while (cursor != null) {
                if (cursor.getId().equals(departmentId)) {
                    throw new AppException("Circular department hierarchy detected", HttpStatus.BAD_REQUEST);
                }
                if (!visited.add(cursor.getId())) {
                    break;
                }
                cursor = cursor.getParentDepartment();
            }
        }

        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;

        organizationMapper.updateDepartmentFromRequest(dept, branch, parent, request, code);
        return organizationMapper.toDepartmentResponse(departmentRepository.save(dept));
    }

    @Override
    @Transactional
    public void deleteDepartment(UUID tenantId, UUID departmentId) {
        Department dept = departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(departmentId, tenantId)
                .orElseThrow(() -> new AppException("Department not found", HttpStatus.NOT_FOUND));

        if (departmentRepository.existsByParentDepartmentIdAndIsDeletedFalse(departmentId)) {
            throw new AppException("Cannot delete department that has child departments", HttpStatus.CONFLICT);
        }
        if (jobPositionRepository.existsByDepartmentIdAndIsDeletedFalse(departmentId)) {
            throw new AppException("Cannot delete department referenced by job positions", HttpStatus.CONFLICT);
        }

        dept.setIsDeleted(true);
        dept.setDeletedAt(Instant.now());
        departmentRepository.save(dept);
        usageTrackingService.recordUsage(tenantId, FeatureCodes.MAX_DEPARTMENTS,
                departmentRepository.countByTenantIdAndIsDeletedFalse(tenantId));
    }

    // ─────────────────────────────────────────────────────────────
    // 5. Designations
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<DesignationResponse> listDesignations(UUID tenantId) {
        return designationRepository.findAllByTenantIdAndIsDeletedFalseOrderByLevelDescTitleAsc(tenantId)
                .stream().map(organizationMapper::toDesignationResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DesignationResponse createDesignation(UUID tenantId, DesignationRequest request) {
        String code = request.getCode().trim().toUpperCase();
        String title = request.getTitle().trim();

        if (designationRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Designation with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }
        if (designationRepository.existsByTenantIdAndTitleIgnoreCaseAndIsDeletedFalse(tenantId, title)) {
            throw new AppException("Designation with title '" + title + "' already exists", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        Designation des = organizationMapper.toDesignationEntity(tenant, request, code);
        return organizationMapper.toDesignationResponse(designationRepository.save(des));
    }

    @Override
    @Transactional
    public DesignationResponse updateDesignation(UUID tenantId, UUID designationId, DesignationRequest request) {
        Designation des = designationRepository.findByIdAndTenantIdAndIsDeletedFalse(designationId, tenantId)
                .orElseThrow(() -> new AppException("Designation not found", HttpStatus.NOT_FOUND));

        String code = request.getCode().trim().toUpperCase();
        String title = request.getTitle().trim();

        if (!des.getCode().equalsIgnoreCase(code) &&
                designationRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Designation with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }
        if (!des.getTitle().equalsIgnoreCase(title) &&
                designationRepository.existsByTenantIdAndTitleIgnoreCaseAndIsDeletedFalse(tenantId, title)) {
            throw new AppException("Designation with title '" + title + "' already exists", HttpStatus.CONFLICT);
        }

        organizationMapper.updateDesignationFromRequest(des, request, code);
        return organizationMapper.toDesignationResponse(designationRepository.save(des));
    }

    @Override
    @Transactional
    public void deleteDesignation(UUID tenantId, UUID designationId) {
        Designation des = designationRepository.findByIdAndTenantIdAndIsDeletedFalse(designationId, tenantId)
                .orElseThrow(() -> new AppException("Designation not found", HttpStatus.NOT_FOUND));

        if (jobPositionRepository.existsByDesignationIdAndIsDeletedFalse(designationId)) {
            throw new AppException("Cannot delete designation referenced by job positions", HttpStatus.CONFLICT);
        }

        des.setIsDeleted(true);
        des.setDeletedAt(Instant.now());
        designationRepository.save(des);
    }

    // ─────────────────────────────────────────────────────────────
    // 6. Job Positions
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<JobPositionResponse> listJobPositions(UUID tenantId) {
        return jobPositionRepository.findAllByTenantIdAndIsDeletedFalseOrderByTitleAsc(tenantId)
                .stream().map(organizationMapper::toJobPositionResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public JobPositionResponse createJobPosition(UUID tenantId, JobPositionRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (jobPositionRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Job position with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        Department dept = departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getDepartmentId(), tenantId)
                .orElseThrow(() -> new AppException("Department not found", HttpStatus.NOT_FOUND));
        Designation des = designationRepository
                .findByIdAndTenantIdAndIsDeletedFalse(request.getDesignationId(), tenantId)
                .orElseThrow(() -> new AppException("Designation not found", HttpStatus.NOT_FOUND));
        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;
        WorkLocation location = request.getWorkLocationId() != null
                ? workLocationRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getWorkLocationId(), tenantId)
                        .orElseThrow(() -> new AppException("Work location not found", HttpStatus.NOT_FOUND))
                : null;

        JobPosition jp = organizationMapper.toJobPositionEntity(tenant, dept, des, branch, location, request, code);
        return organizationMapper.toJobPositionResponse(jobPositionRepository.save(jp));
    }

    @Override
    @Transactional
    public JobPositionResponse updateJobPosition(UUID tenantId, UUID positionId, JobPositionRequest request) {
        JobPosition jp = jobPositionRepository.findByIdAndTenantIdAndIsDeletedFalse(positionId, tenantId)
                .orElseThrow(() -> new AppException("Job position not found", HttpStatus.NOT_FOUND));

        String code = request.getCode().trim().toUpperCase();
        if (!jp.getCode().equalsIgnoreCase(code) &&
                jobPositionRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Job position with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }

        Department dept = departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getDepartmentId(), tenantId)
                .orElseThrow(() -> new AppException("Department not found", HttpStatus.NOT_FOUND));
        Designation des = designationRepository
                .findByIdAndTenantIdAndIsDeletedFalse(request.getDesignationId(), tenantId)
                .orElseThrow(() -> new AppException("Designation not found", HttpStatus.NOT_FOUND));
        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;
        WorkLocation location = request.getWorkLocationId() != null
                ? workLocationRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getWorkLocationId(), tenantId)
                        .orElseThrow(() -> new AppException("Work location not found", HttpStatus.NOT_FOUND))
                : null;

        organizationMapper.updateJobPositionFromRequest(jp, dept, des, branch, location, request, code);
        return organizationMapper.toJobPositionResponse(jobPositionRepository.save(jp));
    }

    @Override
    @Transactional
    public void deleteJobPosition(UUID tenantId, UUID positionId) {
        JobPosition jp = jobPositionRepository.findByIdAndTenantIdAndIsDeletedFalse(positionId, tenantId)
                .orElseThrow(() -> new AppException("Job position not found", HttpStatus.NOT_FOUND));

        if (reportingRelationshipRepository.existsByPositionIdOrReportsToPositionIdAndIsDeletedFalse(positionId,
                positionId)) {
            throw new AppException("Cannot delete job position referenced in reporting relationships",
                    HttpStatus.CONFLICT);
        }

        jp.setIsDeleted(true);
        jp.setDeletedAt(Instant.now());
        jobPositionRepository.save(jp);
    }

    // ─────────────────────────────────────────────────────────────
    // 7. Reporting Relationships
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ReportingRelationshipResponse> listReportingRelationships(UUID tenantId) {
        return reportingRelationshipRepository.findAllByTenantIdAndIsDeletedFalse(tenantId)
                .stream().map(organizationMapper::toReportingResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReportingRelationshipResponse createReportingRelationship(UUID tenantId,
            ReportingRelationshipRequest request) {
        if (request.getPositionId().equals(request.getReportsToPositionId())) {
            throw new AppException("A job position cannot report to itself", HttpStatus.BAD_REQUEST);
        }

        ReportingRelationshipType type = request.getRelationshipType() != null
                ? request.getRelationshipType()
                : ReportingRelationshipType.PRIMARY;

        if (reportingRelationshipRepository
                .existsByTenantIdAndPositionIdAndReportsToPositionIdAndRelationshipTypeAndIsDeletedFalse(
                        tenantId, request.getPositionId(), request.getReportsToPositionId(), type)) {
            throw new AppException("Reporting relationship already exists", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        JobPosition position = jobPositionRepository
                .findByIdAndTenantIdAndIsDeletedFalse(request.getPositionId(), tenantId)
                .orElseThrow(() -> new AppException("Position not found", HttpStatus.NOT_FOUND));
        JobPosition reportsTo = jobPositionRepository
                .findByIdAndTenantIdAndIsDeletedFalse(request.getReportsToPositionId(), tenantId)
                .orElseThrow(() -> new AppException("Reports-to position not found", HttpStatus.NOT_FOUND));

        // Cycle detection for reporting lines
        List<ReportingRelationship> existing = reportingRelationshipRepository
                .findAllByTenantIdAndIsDeletedFalse(tenantId);
        Map<UUID, List<UUID>> graph = new HashMap<>();
        for (ReportingRelationship rr : existing) {
            graph.computeIfAbsent(rr.getPosition().getId(), k -> new ArrayList<>())
                    .add(rr.getReportsToPosition().getId());
        }
        // Check if reportsTo can reach position
        Queue<UUID> queue = new LinkedList<>();
        Set<UUID> visited = new HashSet<>();
        queue.add(reportsTo.getId());
        while (!queue.isEmpty()) {
            UUID curr = queue.poll();
            if (curr.equals(position.getId())) {
                throw new AppException("Circular reporting relationship detected", HttpStatus.BAD_REQUEST);
            }
            if (visited.add(curr)) {
                queue.addAll(graph.getOrDefault(curr, List.of()));
            }
        }

        ReportingRelationship rel = organizationMapper.toReportingEntity(tenant, position, reportsTo, type);
        return organizationMapper.toReportingResponse(reportingRelationshipRepository.save(rel));
    }

    @Override
    @Transactional
    public void deleteReportingRelationship(UUID tenantId, UUID relationshipId) {
        ReportingRelationship rel = reportingRelationshipRepository
                .findByIdAndTenantIdAndIsDeletedFalse(relationshipId, tenantId)

                .orElseThrow(() -> new AppException("Reporting relationship not found", HttpStatus.NOT_FOUND));

        rel.setIsDeleted(true);
        rel.setDeletedAt(Instant.now());
        reportingRelationshipRepository.save(rel);
    }

    // ─────────────────────────────────────────────────────────────
    // 8. Full Organization Structure
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public OrganizationStructureResponse getOrganizationStructure(UUID tenantId) {
        return OrganizationStructureResponse.builder()
                .profile(getOrganizationProfile(tenantId))
                .branches(listBranches(tenantId))
                .locations(listWorkLocations(tenantId))
                .departmentTree(getDepartmentTree(tenantId))
                .designations(listDesignations(tenantId))
                .positions(listJobPositions(tenantId))
                .reportingRelationships(listReportingRelationships(tenantId))
                .build();
    }
}
