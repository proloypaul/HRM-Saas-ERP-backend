package com.hrm.saas.domain.organization.service;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.organization.dto.request.DepartmentRequest;
import com.hrm.saas.domain.organization.dto.response.DepartmentResponse;
import com.hrm.saas.domain.organization.entity.Department;
import com.hrm.saas.domain.organization.mapper.OrganizationMapper;
import com.hrm.saas.domain.organization.repository.*;
import com.hrm.saas.domain.organization.service.impl.OrganizationServiceImpl;
import com.hrm.saas.domain.subscription.constant.FeatureCodes;
import com.hrm.saas.domain.subscription.service.EntitlementService;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Phase 06 - Step 6.4 Organization Management Tests")
class OrganizationServiceImplTest {

    @Mock private OrganizationRepository organizationRepository;
    @Mock private BranchRepository branchRepository;
    @Mock private WorkLocationRepository workLocationRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private DesignationRepository designationRepository;
    @Mock private JobPositionRepository jobPositionRepository;
    @Mock private ReportingRelationshipRepository reportingRelationshipRepository;
    @Mock private TenantRepository tenantRepository;
    @Mock private EntitlementService entitlementService;
    @Mock private UsageTrackingService usageTrackingService;

    @Spy
    private OrganizationMapper organizationMapper = new OrganizationMapper();

    private OrganizationServiceImpl organizationService;

    private Tenant tenantA;
    private Tenant tenantB;

    @BeforeEach
    void setUp() {
        organizationService = new OrganizationServiceImpl(
                organizationRepository,
                branchRepository,
                workLocationRepository,
                departmentRepository,
                designationRepository,
                jobPositionRepository,
                reportingRelationshipRepository,
                tenantRepository,
                organizationMapper,
                entitlementService,
                usageTrackingService
        );

        tenantA = Tenant.builder().id(UUID.randomUUID()).name("Alpha Corp").slug("alpha").build();
        tenantB = Tenant.builder().id(UUID.randomUUID()).name("Beta Ltd").slug("beta").build();
    }

    @Test
    @DisplayName("1. Two tenants cannot share departments (strict tenant isolation)")
    void shouldIsolateDepartmentsBetweenTenants() {
        Department deptA = Department.builder()
                .id(UUID.randomUUID())
                .tenant(tenantA)
                .code("ENG")
                .name("Engineering")
                .build();

        when(departmentRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantA.getId()))
                .thenReturn(List.of(deptA));
        when(departmentRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantB.getId()))
                .thenReturn(List.of());

        List<DepartmentResponse> listA = organizationService.listDepartments(tenantA.getId());
        List<DepartmentResponse> listB = organizationService.listDepartments(tenantB.getId());

        assertThat(listA).hasSize(1);
        assertThat(listA.get(0).getName()).isEqualTo("Engineering");
        assertThat(listB).isEmpty();
    }

    @Test
    @DisplayName("2. Department hierarchy cannot create circular references (A -> B -> A)")
    void shouldRejectCircularDepartmentHierarchy() {
        UUID deptAId = UUID.randomUUID();
        UUID deptBId = UUID.randomUUID();

        Department deptA = Department.builder().id(deptAId).tenant(tenantA).code("ENG").name("Engineering").build();
        Department deptB = Department.builder().id(deptBId).tenant(tenantA).code("BE").name("Backend").parentDepartment(deptA).build();

        when(departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(deptAId, tenantA.getId()))
                .thenReturn(Optional.of(deptA));
        when(departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(deptBId, tenantA.getId()))
                .thenReturn(Optional.of(deptB));

        DepartmentRequest updateToCycle = DepartmentRequest.builder()
                .code("ENG")
                .name("Engineering")
                .parentDepartmentId(deptBId)
                .build();

        assertThatThrownBy(() -> organizationService.updateDepartment(tenantA.getId(), deptAId, updateToCycle))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(appEx.getMessage()).contains("Circular department hierarchy");
                });
    }

    @Test
    @DisplayName("3. Duplicate department names/codes are rejected within same tenant")
    void shouldRejectDuplicateDepartmentNameWithinSameTenant() {
        DepartmentRequest req = DepartmentRequest.builder()
                .code("ENG")
                .name("Engineering")
                .build();

        when(departmentRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantA.getId(), "ENG"))
                .thenReturn(false);
        when(departmentRepository.existsByTenantIdAndNameIgnoreCaseAndIsDeletedFalse(tenantA.getId(), "Engineering"))
                .thenReturn(true);

        assertThatThrownBy(() -> organizationService.createDepartment(tenantA.getId(), req))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(appEx.getMessage()).contains("already exists");
                });

        verify(entitlementService).validateLimit(tenantA.getId(), FeatureCodes.MAX_DEPARTMENTS, 1L);
    }

    @Test
    @DisplayName("4. Departments referenced by child departments or job positions cannot be deleted")
    void shouldBlockDeletionOfReferencedDepartment() {
        UUID deptId = UUID.randomUUID();
        Department dept = Department.builder().id(deptId).tenant(tenantA).code("ENG").name("Engineering").build();

        when(departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(deptId, tenantA.getId()))
                .thenReturn(Optional.of(dept));
        when(departmentRepository.existsByParentDepartmentIdAndIsDeletedFalse(deptId)).thenReturn(false);
        when(jobPositionRepository.existsByDepartmentIdAndIsDeletedFalse(deptId)).thenReturn(true);

        assertThatThrownBy(() -> organizationService.deleteDepartment(tenantA.getId(), deptId))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(appEx.getMessage()).contains("referenced by job positions");
                });
    }
}
