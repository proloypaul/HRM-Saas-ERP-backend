package com.hrm.saas.domain.attendance.engine;

import com.hrm.saas.domain.attendance.entity.OvertimePolicy;

public interface OvertimeCalculator {

    int calculateDailyOvertime(int workedMinutes, int standardWorkMinutes, OvertimePolicy policy);
}
