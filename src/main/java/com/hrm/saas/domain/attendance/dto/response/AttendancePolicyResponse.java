package com.hrm.saas.domain.attendance.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendancePolicyResponse {
    private UUID id;
    private UUID branchId;
    private String branchName;
    private String name;
    private Boolean isDefault;
    private Boolean allowMultipleCheckIns;
    private Boolean requireGeoLocation;
    private Boolean requireApprovalForAdjustment;
    private Integer autoCheckoutHours;
    private Boolean lateCalculationEnabled;
    private Boolean earlyDepartureCalculationEnabled;
    private Integer halfDayThresholdMinutes;
    private Integer absentThresholdMinutes;
    private String roundingStrategy;
    private Boolean isActive;
}
