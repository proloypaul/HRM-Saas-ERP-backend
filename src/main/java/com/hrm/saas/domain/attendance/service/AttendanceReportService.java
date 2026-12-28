package com.hrm.saas.domain.attendance.service;

import com.hrm.saas.domain.attendance.dto.response.AttendanceRecordResponse;
import com.hrm.saas.domain.attendance.dto.response.DailyAttendanceSummaryResponse;
import com.hrm.saas.domain.attendance.dto.response.MonthlyEmployeeAttendanceReport;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AttendanceReportService {

    Page<AttendanceRecordResponse> listRecords(
            UUID tenantId, LocalDate dateFrom, LocalDate dateTo,
            UUID employeeId, UUID departmentId, UUID branchId,
            AttendanceStatus status, Pageable pageable);

    List<AttendanceRecordResponse> getMyAttendance(
            UUID tenantId, UUID actorUserId, LocalDate dateFrom, LocalDate dateTo);

    DailyAttendanceSummaryResponse getDailySummary(UUID tenantId, LocalDate date);

    List<MonthlyEmployeeAttendanceReport> getMonthlyReport(
            UUID tenantId, int year, int month, UUID departmentId, UUID branchId);

    byte[] exportMonthlyCsv(UUID tenantId, int year, int month, UUID departmentId, UUID branchId);
}
