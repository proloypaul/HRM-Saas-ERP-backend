package com.hrm.saas.domain.attendance.service;

import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.tenant.entity.Tenant;
import org.springframework.stereotype.Service;

import java.time.*;

@Service
public class TimezoneService {

    public ZoneId getBranchZone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return ZoneOffset.UTC;
        }
        return ZoneId.of(timezone);
    }

    public ZoneId resolveEffectiveZone(Branch branch, Tenant tenant) {
        if (branch != null && branch.getTimezone() != null && !branch.getTimezone().isBlank()) {
            return ZoneId.of(branch.getTimezone());
        }
        if (tenant != null && tenant.getTimezone() != null && !tenant.getTimezone().isBlank()) {
            return ZoneId.of(tenant.getTimezone());
        }
        return ZoneOffset.UTC;
    }

    public ZonedDateTime getCurrentBranchTime(String timezone) {
        return ZonedDateTime.now(getBranchZone(timezone));
    }

    public LocalDate getCurrentBranchDate(String timezone) {
        return LocalDate.now(getBranchZone(timezone));
    }

    public LocalTime getCurrentBranchLocalTime(String timezone) {
        return LocalTime.now(getBranchZone(timezone));
    }

    public Instant getCurrentInstant() {
        return Instant.now();
    }
}
