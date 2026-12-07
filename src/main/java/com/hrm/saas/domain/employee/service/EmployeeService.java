package com.hrm.saas.domain.employee.service;

import com.hrm.saas.domain.employee.dto.request.*;
import com.hrm.saas.domain.employee.dto.response.*;
import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface EmployeeService {

    // 1-4. Core Employee CRUD & Search
    EmployeeSummaryResponse createEmployee(UUID tenantId, CreateEmployeeRequest request, UUID actorUserId);
    Page<EmployeeSummaryResponse> listEmployees(
            UUID tenantId, String search, UUID departmentId, UUID branchId,
            UUID designationId, EmployeeStatus status, EmploymentType employmentType, Pageable pageable);
    EmployeeDetailResponse getEmployeeDetails(UUID tenantId, UUID employeeId, boolean includeSensitive);
    EmployeeSummaryResponse updateEmployee(UUID tenantId, UUID employeeId, UpdateEmployeeRequest request, UUID actorUserId);
    void deleteEmployee(UUID tenantId, UUID employeeId);

    // 5. Profile
    EmployeeProfileResponse updateProfile(UUID tenantId, UUID employeeId, EmployeeProfileRequest request);

    // 6. Addresses
    List<EmployeeAddressResponse> listAddresses(UUID tenantId, UUID employeeId);
    EmployeeAddressResponse addAddress(UUID tenantId, UUID employeeId, EmployeeAddressRequest request);
    void deleteAddress(UUID tenantId, UUID employeeId, UUID addressId);

    // Contacts
    List<EmployeeContactResponse> listContacts(UUID tenantId, UUID employeeId);
    EmployeeContactResponse addContact(UUID tenantId, UUID employeeId, EmployeeContactRequest request);
    void deleteContact(UUID tenantId, UUID employeeId, UUID contactId);

    // 7. Education
    List<EmployeeEducationResponse> listEducations(UUID tenantId, UUID employeeId);
    EmployeeEducationResponse addEducation(UUID tenantId, UUID employeeId, EmployeeEducationRequest request);
    void deleteEducation(UUID tenantId, UUID employeeId, UUID educationId);

    // 8. Experience
    List<EmployeeExperienceResponse> listExperiences(UUID tenantId, UUID employeeId);
    EmployeeExperienceResponse addExperience(UUID tenantId, UUID employeeId, EmployeeExperienceRequest request);
    void deleteExperience(UUID tenantId, UUID employeeId, UUID experienceId);

    // 9. Emergency Contacts
    List<EmployeeEmergencyContactResponse> listEmergencyContacts(UUID tenantId, UUID employeeId);
    EmployeeEmergencyContactResponse addEmergencyContact(UUID tenantId, UUID employeeId, EmployeeEmergencyContactRequest request);
    void deleteEmergencyContact(UUID tenantId, UUID employeeId, UUID contactId);

    // Bank Accounts
    List<EmployeeBankAccountResponse> listBankAccounts(UUID tenantId, UUID employeeId, boolean includeSensitive);
    EmployeeBankAccountResponse addBankAccount(UUID tenantId, UUID employeeId, EmployeeBankAccountRequest request, boolean includeSensitive);
    void deleteBankAccount(UUID tenantId, UUID employeeId, UUID accountId);

    // 10. Documents & S3 Presign
    PresignUploadResponse presignUpload(UUID tenantId, UUID employeeId, PresignUploadRequest request);
    List<EmployeeDocumentResponse> listDocuments(UUID tenantId, UUID employeeId);
    EmployeeDocumentResponse addDocument(UUID tenantId, UUID employeeId, EmployeeDocumentRequest request);
    void deleteDocument(UUID tenantId, UUID employeeId, UUID documentId);

    // 11-14. Lifecycle & History
    EmployeeSummaryResponse changeStatus(UUID tenantId, UUID employeeId, EmployeeLifecycleRequest request, UUID actorUserId);
    EmployeeSummaryResponse terminateEmployee(UUID tenantId, UUID employeeId, EmployeeLifecycleRequest request, UUID actorUserId);
    EmployeeSummaryResponse rejoinEmployee(UUID tenantId, UUID employeeId, EmployeeLifecycleRequest request, UUID actorUserId);
    EmployeeHistoryResponse getHistory(UUID tenantId, UUID employeeId);

    // Step 7.3. Invite to ERP
    InviteEmployeeResponse inviteToErp(UUID tenantId, UUID employeeId, InviteEmployeeRequest request);
}
