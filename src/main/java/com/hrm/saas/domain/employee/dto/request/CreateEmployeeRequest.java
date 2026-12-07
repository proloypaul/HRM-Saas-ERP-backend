package com.hrm.saas.domain.employee.dto.request;

import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmployeeRequest {
    @NotBlank(message = "Employee code is required")
    private String employeeCode;

    @NotBlank(message = "First name is required")
    private String firstName;

    private String middleName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Work email is required")
    @Email(message = "Invalid work email format")
    private String workEmail;

    private String workPhone;

    private EmployeeStatus status;
    private EmploymentType employmentType;

    @NotNull(message = "Hire date is required")
    private LocalDate hireDate;

    private LocalDate probationEndDate;
    private UUID branchId;
    private UUID workLocationId;
    private UUID departmentId;
    private UUID designationId;
    private UUID jobPositionId;
    private UUID reportingManagerId;
}
