package com.hrm.saas.domain.employee.dto.response;

import com.hrm.saas.domain.employee.enums.ContactType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeContactResponse {
    private UUID id;
    private ContactType contactType;
    private String contactValue;
    private Boolean isPrimary;
}
