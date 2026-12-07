package com.hrm.saas.domain.employee.dto.request;

import com.hrm.saas.domain.employee.enums.ContactType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeContactRequest {
    @NotNull(message = "Contact type is required")
    private ContactType contactType;

    @NotBlank(message = "Contact value is required")
    private String contactValue;

    private Boolean isPrimary;
}
