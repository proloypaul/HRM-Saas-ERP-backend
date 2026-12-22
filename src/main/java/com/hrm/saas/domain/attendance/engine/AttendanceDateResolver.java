package com.hrm.saas.domain.attendance.engine;

import com.hrm.saas.domain.attendance.entity.Shift;
import com.hrm.saas.domain.attendance.util.AttendanceTimeUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

@Component
public class AttendanceDateResolver {

    public LocalDate resolveAttendanceDate(Instant punchTime, ZoneId tenantZone, Shift shift) {
        LocalDate localDate = AttendanceTimeUtils.getLocalDate(punchTime, tenantZone);
        if (shift != null && Boolean.TRUE.equals(shift.getIsOvernight())) {
            LocalTime localTime = AttendanceTimeUtils.toTenantTime(punchTime, tenantZone).toLocalTime();
            // If punch occurs after midnight but before or around shift end, attribute to previous day's shift start
            if (localTime.isBefore(shift.getEndTime().plusHours(2))) {
                return localDate.minusDays(1);
            }
        }
        return localDate;
    }
}
