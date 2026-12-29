package com.hrm.saas.domain.attendance.dto.request;

import com.hrm.saas.domain.attendance.enums.OvertimeCalculationType;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OvertimePolicyRequest {

    private UUID branchId;

    @NotBlank(message = "Overtime policy name is required")
    private String name;

    @Builder.Default
    private OvertimeCalculationType calculationType = OvertimeCalculationType.DAILY;

    @Builder.Default
    private Integer dailyThresholdMinutes = 30;

    private Integer weeklyThresholdMinutes;

    @Builder.Default
    private Integer maxDailyOvertimeMinutes = 240;

    private Integer maxWeeklyOvertimeMinutes;

    @Builder.Default
    private Integer roundingIncrementMinutes = 15;

    @Builder.Default
    private String roundingMode = "FLOOR";

    @Builder.Default
    private Boolean isApprovalRequired = false;

    @Builder.Default
    private Boolean isDefault = false;

    @Builder.Default
    private Boolean isActive = true;
}
