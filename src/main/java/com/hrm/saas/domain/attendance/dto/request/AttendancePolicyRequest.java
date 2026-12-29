package com.hrm.saas.domain.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendancePolicyRequest {

    private UUID branchId;

    @NotBlank(message = "Policy name is required")
    private String name;

    @Builder.Default
    private Boolean isDefault = false;

    @Builder.Default
    private Boolean allowMultipleCheckIns = false;

    @Builder.Default
    private Boolean requireGeoLocation = false;

    @Builder.Default
    private Boolean requireApprovalForAdjustment = true;

    private Integer autoCheckoutHours;

    @Builder.Default
    private Boolean lateCalculationEnabled = true;

    @Builder.Default
    private Boolean earlyDepartureCalculationEnabled = true;

    @Builder.Default
    private Integer halfDayThresholdMinutes = 240;

    @Builder.Default
    private Integer absentThresholdMinutes = 120;

    @Builder.Default
    private String roundingStrategy = "NONE";

    @Builder.Default
    private Boolean isActive = true;
}
