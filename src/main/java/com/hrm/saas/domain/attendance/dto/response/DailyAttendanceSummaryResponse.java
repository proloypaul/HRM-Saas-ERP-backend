package com.hrm.saas.domain.attendance.dto.response;

import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyAttendanceSummaryResponse {
    private LocalDate date;
    private long totalRecords;
    private long presentCount;
    private long lateCount;
    private long halfDayCount;
    private long absentCount;
    private long onLeaveCount;
    private long holidayCount;
    private long weekendCount;
    private long missingCheckoutCount;
}
