package com.hrm.saas.domain.employee.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeBankAccountRequest {
    @NotBlank(message = "Bank name is required")
    private String bankName;

    private String branchName;

    @NotBlank(message = "Account holder name is required")
    private String accountHolderName;

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    private String routingNumber;
    private String swiftCode;
    private String currency;
    private Boolean isPrimary;
}
