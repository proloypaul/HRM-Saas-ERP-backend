package com.hrm.saas.domain.employee.dto.request;

import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeLifecycleRequest {
    private EmployeeStatus newStatus;

    @NotNull(message = "Effective date is required")
    private LocalDate effectiveDate;

    private String reason;
}
