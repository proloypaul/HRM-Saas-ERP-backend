package com.hrm.saas.domain.attendance.engine;

import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record AttendanceCalculationInputs(
        String timezone,
        UUID shiftId,
        Integer shiftVersion,
        UUID attendancePolicyId,
        UUID overtimePolicyId,
        int standardWorkMinutes,
        int graceInMinutes,
        int graceOutMinutes,
        List<SessionInput> sessions
) {
    @Builder
    public record SessionInput(UUID sessionId, Instant checkInTime, Instant checkOutTime, int workedMinutes) {}
}
