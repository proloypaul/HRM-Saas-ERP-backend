package com.hrm.saas.domain.employee.dto.request;

import com.hrm.saas.domain.employee.enums.Gender;
import com.hrm.saas.domain.employee.enums.MaritalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProfileRequest {
    private LocalDate dateOfBirth;
    private Gender gender;
    private MaritalStatus maritalStatus;
    private String nationality;
    private String bloodGroup;
    private String nationalIdNumber;
    private String passportNumber;
    private String taxIdNumber;
    private String avatarUrl;
    private String avatarS3Key;
    private String bio;
}
