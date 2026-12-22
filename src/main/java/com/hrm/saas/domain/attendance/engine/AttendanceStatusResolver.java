package com.hrm.saas.domain.attendance.engine;

import com.hrm.saas.domain.attendance.entity.AttendancePolicy;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import org.springframework.stereotype.Component;

@Component
public class AttendanceStatusResolver {

    public AttendanceStatus resolve(
            int workedMinutes,
            int lateMinutes,
            boolean isHoliday,
            boolean isWeekend,
            boolean hasOpenSession,
            AttendancePolicy policy) {

        if (isHoliday && workedMinutes == 0) {
            return AttendanceStatus.HOLIDAY;
        }
        if (isWeekend && workedMinutes == 0) {
            return AttendanceStatus.WEEKEND;
        }
        if (hasOpenSession) {
            return lateMinutes > 0 ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;
        }

        int absentThreshold = policy != null ? policy.getAbsentThresholdMinutes() : 120;
        int halfDayThreshold = policy != null ? policy.getHalfDayThresholdMinutes() : 240;

        if (workedMinutes < absentThreshold) {
            return AttendanceStatus.ABSENT;
        }
        if (workedMinutes < halfDayThreshold) {
            return AttendanceStatus.HALF_DAY;
        }
        if (lateMinutes > 0) {
            return AttendanceStatus.LATE;
        }
        return AttendanceStatus.PRESENT;
    }
}
