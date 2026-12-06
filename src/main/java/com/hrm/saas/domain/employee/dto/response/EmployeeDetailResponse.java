package com.hrm.saas.domain.employee.dto.response;

import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDetailResponse {
    private UUID id;
    private UUID userId;
    private String employeeCode;
    private String firstName;
    private String middleName;
    private String lastName;
    private String fullName;
    private String workEmail;
    private String workPhone;
    private EmployeeStatus status;
    private EmploymentType employmentType;
    private LocalDate hireDate;
    private LocalDate probationEndDate;
    private LocalDate confirmationDate;
    private LocalDate terminationDate;
    private String terminationReason;
    private UUID branchId;
    private String branchName;
    private UUID workLocationId;
    private String workLocationName;
    private UUID departmentId;
    private String departmentName;
    private UUID designationId;
    private String designationTitle;
    private UUID jobPositionId;
    private String jobPositionTitle;
    private UUID reportingManagerId;
    private String reportingManagerName;
    private EmployeeProfileResponse profile;
    private List<EmployeeAddressResponse> addresses;
    private List<EmployeeContactResponse> contacts;
    private List<EmployeeEmergencyContactResponse> emergencyContacts;
    private List<EmployeeEducationResponse> educations;
    private List<EmployeeExperienceResponse> experiences;
    private List<EmployeeBankAccountResponse> bankAccounts;
    private List<EmployeeDocumentResponse> documents;
    private Instant createdAt;
}
