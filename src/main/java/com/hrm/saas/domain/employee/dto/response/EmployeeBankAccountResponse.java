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
public class EmployeeBankAccountResponse {
    private UUID id;
    private String bankName;
    private String branchName;
    private String accountHolderName;
    private String accountNumber;
    private String routingNumber;
    private String swiftCode;
    private String currency;
    private Boolean isPrimary;
}
