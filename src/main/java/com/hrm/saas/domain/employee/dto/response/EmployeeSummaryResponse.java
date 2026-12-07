package com.hrm.saas.domain.employee.dto.response;

import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeSummaryResponse {
    private UUID id;
    private UUID userId;
    private String employeeCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String workEmail;
    private String workPhone;
    private EmployeeStatus status;
    private EmploymentType employmentType;
    private LocalDate hireDate;
    private UUID branchId;
    private String branchName;
    private UUID departmentId;
    private String departmentName;
    private UUID designationId;
    private String designationTitle;
    private UUID jobPositionId;
    private String jobPositionTitle;
    private String avatarUrl;
    private Instant createdAt;
}
