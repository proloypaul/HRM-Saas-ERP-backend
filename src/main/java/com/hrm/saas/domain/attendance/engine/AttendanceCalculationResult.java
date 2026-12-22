package com.hrm.saas.domain.attendance.engine;

import com.hrm.saas.domain.attendance.enums.AttendanceStatus;

import java.time.Instant;
import java.time.LocalDate;

public record AttendanceCalculationResult(
        LocalDate attendanceDate,
        AttendanceStatus status,
        int scheduledWorkMinutes,
        int workedMinutes,
        int breakMinutes,
        int lateMinutes,
        int earlyDepartureMinutes,
        int overtimeMinutes,
        Instant scheduledStart,
        Instant scheduledEnd,
        Instant actualCheckIn,
        Instant actualCheckOut
) {
}
