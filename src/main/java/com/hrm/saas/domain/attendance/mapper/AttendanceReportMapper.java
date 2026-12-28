package com.hrm.saas.domain.attendance.mapper;

import com.hrm.saas.domain.attendance.dto.response.DailyAttendanceSummaryResponse;
import com.hrm.saas.domain.attendance.dto.response.MonthlyEmployeeAttendanceReport;
import com.hrm.saas.domain.attendance.entity.AttendanceRecord;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import com.hrm.saas.domain.employee.entity.Employee;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class AttendanceReportMapper {

    public DailyAttendanceSummaryResponse toDailySummaryResponse(LocalDate date, List<AttendanceRecord> records) {
        return DailyAttendanceSummaryResponse.builder()
                .date(date)
                .totalRecords(records.size())
                .presentCount(records.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count())
                .lateCount(records.stream().filter(r -> r.getStatus() == AttendanceStatus.LATE).count())
                .halfDayCount(records.stream().filter(r -> r.getStatus() == AttendanceStatus.HALF_DAY).count())
                .absentCount(records.stream().filter(r -> r.getStatus() == AttendanceStatus.ABSENT).count())
                .onLeaveCount(records.stream().filter(r -> r.getStatus() == AttendanceStatus.ON_LEAVE).count())
                .holidayCount(records.stream().filter(r -> r.getStatus() == AttendanceStatus.HOLIDAY).count())
                .weekendCount(records.stream().filter(r -> r.getStatus() == AttendanceStatus.WEEKEND).count())
                .missingCheckoutCount(records.stream().filter(r -> Boolean.TRUE.equals(r.getIsMissingCheckout())).count())
                .build();
    }

    public MonthlyEmployeeAttendanceReport toMonthlyReportResponse(
            Employee emp, int year, int month, List<AttendanceRecord> empRecords) {
        return MonthlyEmployeeAttendanceReport.builder()
                .employeeId(emp.getId())
                .employeeCode(emp.getEmployeeCode())
                .employeeName(emp.getFullName())
                .departmentName(emp.getDepartment() != null ? emp.getDepartment().getName() : null)
                .branchName(emp.getBranch() != null ? emp.getBranch().getName() : null)
                .year(year)
                .month(month)
                .presentDays(empRecords.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count())
                .lateDays(empRecords.stream().filter(r -> r.getStatus() == AttendanceStatus.LATE).count())
                .halfDays(empRecords.stream().filter(r -> r.getStatus() == AttendanceStatus.HALF_DAY).count())
                .absentDays(empRecords.stream().filter(r -> r.getStatus() == AttendanceStatus.ABSENT).count())
                .leaveDays(empRecords.stream().filter(r -> r.getStatus() == AttendanceStatus.ON_LEAVE).count())
                .holidayDays(empRecords.stream().filter(r -> r.getStatus() == AttendanceStatus.HOLIDAY).count())
                .weekendDays(empRecords.stream().filter(r -> r.getStatus() == AttendanceStatus.WEEKEND).count())
                .totalWorkedMinutes(empRecords.stream().mapToLong(AttendanceRecord::getWorkedMinutes).sum())
                .totalOvertimeMinutes(empRecords.stream().mapToLong(AttendanceRecord::getOvertimeMinutes).sum())
                .totalLateMinutes(empRecords.stream().mapToLong(AttendanceRecord::getLateMinutes).sum())
                .build();
    }
}
