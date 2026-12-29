package com.hrm.saas.domain.attendance.util;

import java.time.*;

public final class AttendanceTimeUtils {

    private AttendanceTimeUtils() {
    }

    public static ZoneId resolveZone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return ZoneOffset.UTC;
        }
        return ZoneId.of(timezone);
    }

    public static ZoneId resolveZone(String branchTimezone, String tenantTimezone) {
        if (branchTimezone != null && !branchTimezone.isBlank()) {
            return ZoneId.of(branchTimezone);
        }
        return resolveZone(tenantTimezone);
    }

    public static LocalDate getLocalDate(Instant instant, ZoneId tenantZone) {
        return instant.atZone(tenantZone).toLocalDate();
    }

    public static ZonedDateTime toTenantTime(Instant instant, ZoneId tenantZone) {
        return instant.atZone(tenantZone);
    }

    public static Instant toUtcInstant(LocalDate date, LocalTime time, ZoneId tenantZone) {
        return ZonedDateTime.of(date, time, tenantZone).toInstant();
    }

    public static Instant resolveShiftEnd(LocalDate shiftStartDate, LocalTime endTime, boolean isOvernight, ZoneId tenantZone) {
        LocalDate endDate = isOvernight ? shiftStartDate.plusDays(1) : shiftStartDate;
        return ZonedDateTime.of(endDate, endTime, tenantZone).toInstant();
    }
}
