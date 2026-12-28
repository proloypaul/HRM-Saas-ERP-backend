package com.hrm.saas.domain.attendance.dto.response;

import com.hrm.saas.domain.attendance.enums.AttendancePeriodStatus;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendancePeriodResponse {
    private UUID id;
    private Integer periodYear;
    private Integer periodMonth;
    private AttendancePeriodStatus status;
    private Instant lockedAt;
    private UUID lockedByUserId;
    private Instant unlockedAt;
}
