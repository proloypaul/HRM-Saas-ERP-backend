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
public class InviteEmployeeResponse {
    private UUID employeeId;
    private UUID userId;
    private String workEmail;
    private String assignedRole;
    private String invitationStatus;
}
