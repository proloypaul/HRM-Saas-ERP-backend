package com.hrm.saas.domain.attendance.dto.response;

import com.hrm.saas.domain.attendance.enums.OvertimeCalculationType;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OvertimePolicyResponse {
    private UUID id;
    private UUID branchId;
    private String branchName;
    private String name;
    private OvertimeCalculationType calculationType;
    private Integer dailyThresholdMinutes;
    private Integer weeklyThresholdMinutes;
    private Integer maxDailyOvertimeMinutes;
    private Integer maxWeeklyOvertimeMinutes;
    private Integer roundingIncrementMinutes;
    private String roundingMode;
    private Boolean isApprovalRequired;
    private Boolean isDefault;
    private Boolean isActive;
}
