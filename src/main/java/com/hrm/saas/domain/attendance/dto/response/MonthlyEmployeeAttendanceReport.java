package com.hrm.saas.domain.attendance.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyEmployeeAttendanceReport {
    private UUID employeeId;
    private String employeeCode;
    private String employeeName;
    private String departmentName;
    private String branchName;
    private int year;
    private int month;
    private long presentDays;
    private long lateDays;
    private long halfDays;
    private long absentDays;
    private long leaveDays;
    private long holidayDays;
    private long weekendDays;
    private long totalWorkedMinutes;
    private long totalOvertimeMinutes;
    private long totalLateMinutes;
}
