package com.hrm.saas.domain.attendance.dto.response;

import lombok.*;

import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftResponse {
    private UUID id;
    private UUID branchId;
    private String branchName;
    private String code;
    private String name;
    private String description;
    private LocalTime startTime;
    private LocalTime endTime;
    private Boolean isOvernight;
    private Integer breakMinutes;
    private Integer graceInMinutes;
    private Integer graceOutMinutes;
    private Integer standardWorkMinutes;
    private Integer currentVersion;
    private Boolean isActive;
}
