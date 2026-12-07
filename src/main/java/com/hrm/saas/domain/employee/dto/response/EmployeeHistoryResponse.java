package com.hrm.saas.domain.employee.dto.response;

import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.employee.enums.EmploymentEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeHistoryResponse {
    private List<StatusHistoryItem> statusHistories;
    private List<EmploymentHistoryItem> employmentHistories;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusHistoryItem {
        private UUID id;
        private EmployeeStatus previousStatus;
        private EmployeeStatus newStatus;
        private LocalDate effectiveDate;
        private String reason;
        private Instant createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmploymentHistoryItem {
        private UUID id;
        private EmploymentEventType eventType;
        private String departmentName;
        private String designationTitle;
        private String branchName;
        private LocalDate effectiveDate;
        private String notes;
        private Instant createdAt;
    }
}
