package com.hrm.saas.domain.employee.controller;

import com.hrm.saas.common.constants.ApiRoutes;
import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.employee.dto.request.*;
import com.hrm.saas.domain.employee.dto.response.*;
import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.employee.service.EmployeeService;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import com.hrm.saas.domain.rbac.service.EffectivePermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiRoutes.Employee.BASE)
@RequiredArgsConstructor
@Tag(name = "Employee Management", description = "Central HRM module for employee directory, onboarding, profiles, documents, lifecycle, and ERP invitations")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EffectivePermissionService effectivePermissionService;

    private boolean canViewSensitive(UserPrincipal principal) {
        if (principal == null || principal.getTenantId() == null) return false;
        if (principal.getRoles() != null && principal.getRoles().contains("TENANT_ADMIN")) return true;
        return effectivePermissionService.hasPermission(principal.getTenantId(), principal.getUserId(), "employee.update")
                || effectivePermissionService.hasPermission(principal.getTenantId(), principal.getUserId(), "payroll.view");
    }

    @PostMapping
    @Operation(summary = "Create a new employee")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.create')")
    public ResponseEntity<ApiResponse<EmployeeSummaryResponse>> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.createEmployee(principal.getTenantId(), request, principal.getUserId()),
                "Employee created successfully"));
    }

    @GetMapping
    @Operation(summary = "List employees with pagination, search, and filters")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<Page<EmployeeSummaryResponse>>> listEmployees(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(required = false) UUID designationId,
            @RequestParam(required = false) EmployeeStatus status,
            @RequestParam(required = false) EmploymentType employmentType,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.listEmployees(principal.getTenantId(), q, departmentId, branchId,
                        designationId, status, employmentType, pageable)));
    }

    @GetMapping(ApiRoutes.Employee.BY_ID)
    @Operation(summary = "Get full employee details")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<EmployeeDetailResponse>> getEmployee(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.getEmployeeDetails(principal.getTenantId(), id, canViewSensitive(principal))));
    }

    @PutMapping(ApiRoutes.Employee.BY_ID)
    @Operation(summary = "Update employee core details")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeSummaryResponse>> updateEmployee(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmployeeRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.updateEmployee(principal.getTenantId(), id, request, principal.getUserId()),
                "Employee updated successfully"));
    }

    @DeleteMapping(ApiRoutes.Employee.BY_ID)
    @Operation(summary = "Soft delete employee and clean up S3 files")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.delete')")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteEmployee(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Employee deleted successfully"));
    }

    @PutMapping(ApiRoutes.Employee.PROFILE)
    @Operation(summary = "Update employee personal profile")
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeProfileResponse>> updateProfile(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.updateProfile(principal.getTenantId(), id, request),
                "Profile updated successfully"));
    }

    // ── Addresses ────────────────────────────────────────────────
    @GetMapping(ApiRoutes.Employee.ADDRESSES)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<List<EmployeeAddressResponse>>> listAddresses(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listAddresses(principal.getTenantId(), id)));
    }

    @PostMapping(ApiRoutes.Employee.ADDRESSES)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeAddressResponse>> addAddress(
            @PathVariable UUID id, @Valid @RequestBody EmployeeAddressRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.addAddress(principal.getTenantId(), id, request), "Address added"));
    }

    @DeleteMapping(ApiRoutes.Employee.ADDRESSES + ApiRoutes.Employee.SUB_BY_ID)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @PathVariable UUID id, @PathVariable UUID subId, @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteAddress(principal.getTenantId(), id, subId);
        return ResponseEntity.ok(ApiResponse.success(null, "Address deleted"));
    }

    // ── Contacts ─────────────────────────────────────────────────
    @GetMapping(ApiRoutes.Employee.CONTACTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<List<EmployeeContactResponse>>> listContacts(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listContacts(principal.getTenantId(), id)));
    }

    @PostMapping(ApiRoutes.Employee.CONTACTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeContactResponse>> addContact(
            @PathVariable UUID id, @Valid @RequestBody EmployeeContactRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.addContact(principal.getTenantId(), id, request), "Contact added"));
    }

    @DeleteMapping(ApiRoutes.Employee.CONTACTS + ApiRoutes.Employee.SUB_BY_ID)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<Void>> deleteContact(
            @PathVariable UUID id, @PathVariable UUID subId, @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteContact(principal.getTenantId(), id, subId);
        return ResponseEntity.ok(ApiResponse.success(null, "Contact deleted"));
    }

    // ── Emergency Contacts ───────────────────────────────────────
    @GetMapping(ApiRoutes.Employee.EMERGENCY_CONTACTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<List<EmployeeEmergencyContactResponse>>> listEmergencyContacts(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listEmergencyContacts(principal.getTenantId(), id)));
    }

    @PostMapping(ApiRoutes.Employee.EMERGENCY_CONTACTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeEmergencyContactResponse>> addEmergencyContact(
            @PathVariable UUID id, @Valid @RequestBody EmployeeEmergencyContactRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.addEmergencyContact(principal.getTenantId(), id, request), "Emergency contact added"));
    }

    @DeleteMapping(ApiRoutes.Employee.EMERGENCY_CONTACTS + ApiRoutes.Employee.SUB_BY_ID)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<Void>> deleteEmergencyContact(
            @PathVariable UUID id, @PathVariable UUID subId, @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteEmergencyContact(principal.getTenantId(), id, subId);
        return ResponseEntity.ok(ApiResponse.success(null, "Emergency contact deleted"));
    }

    // ── Educations ───────────────────────────────────────────────
    @GetMapping(ApiRoutes.Employee.EDUCATIONS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<List<EmployeeEducationResponse>>> listEducations(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listEducations(principal.getTenantId(), id)));
    }

    @PostMapping(ApiRoutes.Employee.EDUCATIONS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeEducationResponse>> addEducation(
            @PathVariable UUID id, @Valid @RequestBody EmployeeEducationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.addEducation(principal.getTenantId(), id, request), "Education added"));
    }

    @DeleteMapping(ApiRoutes.Employee.EDUCATIONS + ApiRoutes.Employee.SUB_BY_ID)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<Void>> deleteEducation(
            @PathVariable UUID id, @PathVariable UUID subId, @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteEducation(principal.getTenantId(), id, subId);
        return ResponseEntity.ok(ApiResponse.success(null, "Education deleted"));
    }

    // ── Experiences ──────────────────────────────────────────────
    @GetMapping(ApiRoutes.Employee.EXPERIENCES)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<List<EmployeeExperienceResponse>>> listExperiences(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listExperiences(principal.getTenantId(), id)));
    }

    @PostMapping(ApiRoutes.Employee.EXPERIENCES)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeExperienceResponse>> addExperience(
            @PathVariable UUID id, @Valid @RequestBody EmployeeExperienceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.addExperience(principal.getTenantId(), id, request), "Experience added"));
    }

    @DeleteMapping(ApiRoutes.Employee.EXPERIENCES + ApiRoutes.Employee.SUB_BY_ID)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(
            @PathVariable UUID id, @PathVariable UUID subId, @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteExperience(principal.getTenantId(), id, subId);
        return ResponseEntity.ok(ApiResponse.success(null, "Experience deleted"));
    }

    // ── Bank Accounts ────────────────────────────────────────────
    @GetMapping(ApiRoutes.Employee.BANK_ACCOUNTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<List<EmployeeBankAccountResponse>>> listBankAccounts(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.listBankAccounts(principal.getTenantId(), id, canViewSensitive(principal))));
    }

    @PostMapping(ApiRoutes.Employee.BANK_ACCOUNTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeBankAccountResponse>> addBankAccount(
            @PathVariable UUID id, @Valid @RequestBody EmployeeBankAccountRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.addBankAccount(principal.getTenantId(), id, request, canViewSensitive(principal)),
                "Bank account added"));
    }

    @DeleteMapping(ApiRoutes.Employee.BANK_ACCOUNTS + ApiRoutes.Employee.SUB_BY_ID)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<Void>> deleteBankAccount(
            @PathVariable UUID id, @PathVariable UUID subId, @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteBankAccount(principal.getTenantId(), id, subId);
        return ResponseEntity.ok(ApiResponse.success(null, "Bank account deleted"));
    }

    // ── Documents & S3 Presign ───────────────────────────────────
    @PostMapping(ApiRoutes.Employee.PRESIGN_UPLOAD)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<PresignUploadResponse>> presignUpload(
            @PathVariable UUID id, @Valid @RequestBody PresignUploadRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.presignUpload(principal.getTenantId(), id, request)));
    }

    @GetMapping(ApiRoutes.Employee.DOCUMENTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<List<EmployeeDocumentResponse>>> listDocuments(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listDocuments(principal.getTenantId(), id)));
    }

    @PostMapping(ApiRoutes.Employee.DOCUMENTS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeDocumentResponse>> addDocument(
            @PathVariable UUID id, @Valid @RequestBody EmployeeDocumentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                employeeService.addDocument(principal.getTenantId(), id, request), "Document saved"));
    }

    @DeleteMapping(ApiRoutes.Employee.DOCUMENTS + ApiRoutes.Employee.SUB_BY_ID)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable UUID id, @PathVariable UUID subId, @AuthenticationPrincipal UserPrincipal principal) {
        employeeService.deleteDocument(principal.getTenantId(), id, subId);
        return ResponseEntity.ok(ApiResponse.success(null, "Document deleted"));
    }

    // ── Lifecycle & History ──────────────────────────────────────
    @PostMapping(ApiRoutes.Employee.STATUS)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeSummaryResponse>> changeStatus(
            @PathVariable UUID id, @Valid @RequestBody EmployeeLifecycleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.changeStatus(principal.getTenantId(), id, request, principal.getUserId()),
                "Employee status updated"));
    }

    @PostMapping(ApiRoutes.Employee.TERMINATE)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeSummaryResponse>> terminateEmployee(
            @PathVariable UUID id, @Valid @RequestBody EmployeeLifecycleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.terminateEmployee(principal.getTenantId(), id, request, principal.getUserId()),
                "Employee terminated"));
    }

    @PostMapping(ApiRoutes.Employee.REJOIN)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.update')")
    public ResponseEntity<ApiResponse<EmployeeSummaryResponse>> rejoinEmployee(
            @PathVariable UUID id, @Valid @RequestBody EmployeeLifecycleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.rejoinEmployee(principal.getTenantId(), id, request, principal.getUserId()),
                "Employee rejoined"));
    }

    @GetMapping(ApiRoutes.Employee.HISTORY)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('employee.view')")
    public ResponseEntity<ApiResponse<EmployeeHistoryResponse>> getHistory(
            @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.getHistory(principal.getTenantId(), id)));
    }

    // ── Step 7.3 Invite to ERP ───────────────────────────────────
    @PostMapping(ApiRoutes.Employee.INVITE)
    @PreAuthorize("hasRole('TENANT_ADMIN') or @perm.has('role.assign')")
    public ResponseEntity<ApiResponse<InviteEmployeeResponse>> inviteToErp(
            @PathVariable UUID id, @RequestBody(required = false) InviteEmployeeRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.inviteToErp(principal.getTenantId(), id, request),
                "Invitation sent successfully"));
    }
}
