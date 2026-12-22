package com.hrm.saas.domain.attendance.engine;

import com.hrm.saas.domain.attendance.entity.OvertimePolicy;
import org.springframework.stereotype.Component;

@Component
public class DefaultOvertimeCalculator implements OvertimeCalculator {

    @Override
    public int calculateDailyOvertime(int workedMinutes, int standardWorkMinutes, OvertimePolicy policy) {
        if (policy == null || !Boolean.TRUE.equals(policy.getIsActive())) {
            return 0;
        }

        int threshold = policy.getDailyThresholdMinutes() != null ? policy.getDailyThresholdMinutes() : 0;
        int rawOvertime = workedMinutes - standardWorkMinutes - threshold;
        if (rawOvertime <= 0) {
            return 0;
        }

        int increment = policy.getRoundingIncrementMinutes() != null && policy.getRoundingIncrementMinutes() > 0
                ? policy.getRoundingIncrementMinutes()
                : 1;
        int rounded = "CEIL".equalsIgnoreCase(policy.getRoundingMode())
                ? ((rawOvertime + increment - 1) / increment) * increment
                : (rawOvertime / increment) * increment;

        if (policy.getMaxDailyOvertimeMinutes() != null) {
            return Math.min(rounded, policy.getMaxDailyOvertimeMinutes());
        }
        return rounded;
    }
}
