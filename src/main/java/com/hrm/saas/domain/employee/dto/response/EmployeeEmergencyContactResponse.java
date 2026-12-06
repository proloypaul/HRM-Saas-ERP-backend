package com.hrm.saas.domain.employee.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeEmergencyContactResponse {
    private UUID id;
    private String name;
    private String relationship;
    private String phone;
    private String alternatePhone;
    private String email;
    private String address;
    private Boolean isPrimary;
}
