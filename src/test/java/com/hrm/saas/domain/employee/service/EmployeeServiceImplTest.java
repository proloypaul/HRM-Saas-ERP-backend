package com.hrm.saas.domain.employee.service;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.common.mail.EmailService;
import com.hrm.saas.common.storage.S3StorageService;
import com.hrm.saas.domain.auth.repository.AuthActionTokenRepository;
import com.hrm.saas.domain.auth.repository.TenantMembershipRepository;
import com.hrm.saas.domain.auth.repository.UserRepository;
import com.hrm.saas.domain.employee.dto.request.CreateEmployeeRequest;
import com.hrm.saas.domain.employee.dto.request.EmployeeLifecycleRequest;
import com.hrm.saas.domain.employee.dto.response.EmployeeDetailResponse;
import com.hrm.saas.domain.employee.dto.response.EmployeeSummaryResponse;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.employee.entity.EmployeeStatusHistory;
import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.employee.mapper.EmployeeMapper;
import com.hrm.saas.domain.employee.repository.*;
import com.hrm.saas.domain.employee.service.impl.EmployeeServiceImpl;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import com.hrm.saas.domain.organization.repository.*;
import com.hrm.saas.domain.rbac.repository.RoleRepository;
import com.hrm.saas.domain.subscription.service.EntitlementService;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private EmployeeProfileRepository profileRepository;
    @Mock private EmployeeAddressRepository addressRepository;
    @Mock private EmployeeContactRepository contactRepository;
    @Mock private EmployeeEmergencyContactRepository emergencyContactRepository;
    @Mock private EmployeeEducationRepository educationRepository;
    @Mock private EmployeeExperienceRepository experienceRepository;
    @Mock private EmployeeBankAccountRepository bankAccountRepository;
    @Mock private EmployeeDocumentRepository documentRepository;
    @Mock private EmployeeStatusHistoryRepository statusHistoryRepository;
    @Mock private EmployeeEmploymentHistoryRepository employmentHistoryRepository;
    @Mock private TenantRepository tenantRepository;
    @Mock private BranchRepository branchRepository;
    @Mock private WorkLocationRepository workLocationRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private DesignationRepository designationRepository;
    @Mock private JobPositionRepository jobPositionRepository;
    @Mock private UserRepository userRepository;
    @Mock private TenantMembershipRepository membershipRepository;
    @Mock private AuthActionTokenRepository actionTokenRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private EntitlementService entitlementService;
    @Mock private UsageTrackingService usageTrackingService;
    @Mock private EmployeeMapper employeeMapper;
    @Mock private S3StorageService storageService;
    @Mock private EmailService emailService;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private UUID tenantAId;
    private UUID tenantBId;
    private Tenant tenantA;

    @BeforeEach
    void setUp() {
        tenantAId = UUID.randomUUID();
        tenantBId = UUID.randomUUID();
        tenantA = Tenant.builder().name("Tenant A").build();
        tenantA.setId(tenantAId);
    }

    @Test
    void createEmployee_belongsToCorrectTenant() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .employeeCode("EMP-001")
                .firstName("Jane")
                .lastName("Doe")
                .workEmail("jane@tenanta.com")
                .hireDate(LocalDate.now())
                .employmentType(EmploymentType.FULL_TIME)
                .status(EmployeeStatus.ACTIVE)
                .build();

        when(tenantRepository.findById(tenantAId)).thenReturn(Optional.of(tenantA));
        when(employeeRepository.existsByTenantIdAndEmployeeCodeIgnoreCaseAndIsDeletedFalse(tenantAId, "EMP-001")).thenReturn(false);
        when(employeeRepository.existsByTenantIdAndWorkEmailIgnoreCaseAndIsDeletedFalse(tenantAId, "jane@tenanta.com")).thenReturn(false);

        Employee mapped = Employee.builder()
                .tenant(tenantA)
                .employeeCode("EMP-001")
                .firstName("Jane")
                .lastName("Doe")
                .workEmail("jane@tenanta.com")
                .status(EmployeeStatus.ACTIVE)
                .build();
        mapped.setId(UUID.randomUUID());

        when(employeeRepository.save(any())).thenReturn(mapped);
        when(employeeMapper.toSummaryResponse(any(), any()))
                .thenReturn(EmployeeSummaryResponse.builder().id(mapped.getId()).employeeCode("EMP-001").build());

        EmployeeSummaryResponse response = employeeService.createEmployee(tenantAId, request, UUID.randomUUID());

        assertThat(response.getEmployeeCode()).isEqualTo("EMP-001");
        verify(tenantRepository).findById(tenantAId);
    }

    @Test
    void createEmployee_duplicateCodeInSameTenant_throwsAppException() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .employeeCode("EMP-001")
                .firstName("Jane")
                .lastName("Doe")
                .workEmail("jane@tenanta.com")
                .hireDate(LocalDate.now())
                .build();

        when(employeeRepository.existsByTenantIdAndEmployeeCodeIgnoreCaseAndIsDeletedFalse(tenantAId, "EMP-001")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(tenantAId, request, UUID.randomUUID()))
                .isInstanceOf(AppException.class);
    }

    @Test
    void createEmployee_departmentFromDifferentTenant_throwsAppException() {
        UUID foreignDeptId = UUID.randomUUID();
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .employeeCode("EMP-002")
                .firstName("John")
                .lastName("Smith")
                .workEmail("john@tenanta.com")
                .hireDate(LocalDate.now())
                .departmentId(foreignDeptId)
                .build();

        when(tenantRepository.findById(tenantAId)).thenReturn(Optional.of(tenantA));
        when(employeeRepository.existsByTenantIdAndEmployeeCodeIgnoreCaseAndIsDeletedFalse(tenantAId, "EMP-002")).thenReturn(false);
        when(employeeRepository.existsByTenantIdAndWorkEmailIgnoreCaseAndIsDeletedFalse(tenantAId, "john@tenanta.com")).thenReturn(false);
        when(departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(foreignDeptId, tenantAId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.createEmployee(tenantAId, request, UUID.randomUUID()))
                .isInstanceOf(AppException.class);
    }

    @Test
    void getEmployeeDetails_withoutSensitivePermission_doesNotFetchOrExposeBankAccounts() {
        UUID empId = UUID.randomUUID();
        Employee emp = Employee.builder().tenant(tenantA).employeeCode("EMP-003").build();
        emp.setId(empId);

        when(employeeRepository.findByIdAndTenantIdAndIsDeletedFalse(empId, tenantAId)).thenReturn(Optional.of(emp));
        when(profileRepository.findByEmployeeIdAndTenantIdAndIsDeletedFalse(empId, tenantAId)).thenReturn(Optional.empty());

        EmployeeDetailResponse response = employeeService.getEmployeeDetails(tenantAId, empId, false);

        assertThat(response.getBankAccounts()).isNullOrEmpty();
    }

    @Test
    void getEmployeeDetails_fromDifferentTenant_throwsAppException() {
        UUID empId = UUID.randomUUID();
        when(employeeRepository.findByIdAndTenantIdAndIsDeletedFalse(empId, tenantBId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeDetails(tenantBId, empId, true))
                .isInstanceOf(AppException.class);
    }

    @Test
    void terminateEmployee_preservesHistoricalInformationAndRecordsStatusHistory() {
        UUID empId = UUID.randomUUID();
        Employee emp = Employee.builder()
                .tenant(tenantA)
                .employeeCode("EMP-004")
                .status(EmployeeStatus.ACTIVE)
                .build();
        emp.setId(empId);

        EmployeeLifecycleRequest request = EmployeeLifecycleRequest.builder()
                .effectiveDate(LocalDate.now())
                .reason("Contract ended")
                .build();

        when(employeeRepository.findByIdAndTenantIdAndIsDeletedFalse(empId, tenantAId)).thenReturn(Optional.of(emp));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));
        when(employeeMapper.toSummaryResponse(any(), any()))
                .thenReturn(EmployeeSummaryResponse.builder().id(empId).status(EmployeeStatus.TERMINATED).build());

        EmployeeSummaryResponse response = employeeService.terminateEmployee(tenantAId, empId, request, UUID.randomUUID());

        assertThat(response.getStatus()).isEqualTo(EmployeeStatus.TERMINATED);
        assertThat(emp.getIsDeleted()).isFalse();
        verify(statusHistoryRepository).save(any(EmployeeStatusHistory.class));
        verify(employeeRepository, never()).delete(any(Employee.class));
    }
}
