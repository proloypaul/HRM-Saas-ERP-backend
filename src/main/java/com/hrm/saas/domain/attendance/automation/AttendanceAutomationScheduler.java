package com.hrm.saas.domain.attendance.automation;

import com.hrm.saas.domain.tenant.entity.Tenant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AttendanceAutomationScheduler {

    private final AttendanceAutomationService automationService;

    @Scheduled(cron = "0 0 * * * *")
    public void runAutoCheckoutJob() {
        for (Tenant tenant : automationService.getActiveTenants()) {
            try {
                automationService.processAutoCheckoutsForTenant(tenant);
            } catch (Exception ex) {
                log.error("Auto-checkout job failed for tenant {}: {}", tenant.getId(), ex.getMessage());
            }
        }
    }

    @Scheduled(cron = "0 30 1 * * *")
    public void runDailyMissingAttendanceJob() {
        for (Tenant tenant : automationService.getActiveTenants()) {
            try {
                automationService.generateDailyMissingAttendanceForTenant(tenant);
            } catch (Exception ex) {
                log.error("Daily missing attendance job failed for tenant {}: {}", tenant.getId(), ex.getMessage());
            }
        }
    }
}
