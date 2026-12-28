package com.hrm.saas.domain.attendance.controller;

import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.attendance.dto.response.AttendanceRecordResponse;
import com.hrm.saas.domain.attendance.dto.response.DailyAttendanceSummaryResponse;
import com.hrm.saas.domain.attendance.dto.response.MonthlyEmployeeAttendanceReport;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import com.hrm.saas.domain.attendance.service.AttendanceReportService;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance - Reports & Analytics", description = "Attendance records, daily summaries, monthly reports, and CSV exports")
public class AttendanceReportController {

    private final AttendanceReportService reportService;

    @GetMapping("/records")
    @Operation(summary = "List attendance records with pagination and filters")
    public ResponseEntity<ApiResponse<Page<AttendanceRecordResponse>>> listRecords(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(required = false) AttendanceStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reportService.listRecords(
                principal.getTenantId(), dateFrom, dateTo, employeeId, departmentId, branchId, status, pageable)));
    }

    @GetMapping("/my-attendance")
    @Operation(summary = "Get current employee's attendance history")
    public ResponseEntity<ApiResponse<List<AttendanceRecordResponse>>> getMyAttendance(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.getMyAttendance(principal.getTenantId(), principal.getUserId(), dateFrom, dateTo)));
    }

    @GetMapping("/reports/daily-summary")
    @Operation(summary = "Get daily attendance summary")
    public ResponseEntity<ApiResponse<DailyAttendanceSummaryResponse>> getDailySummary(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.getDailySummary(principal.getTenantId(), date)));
    }

    @GetMapping("/reports/monthly")
    @Operation(summary = "Get monthly employee attendance report")
    public ResponseEntity<ApiResponse<List<MonthlyEmployeeAttendanceReport>>> getMonthlyReport(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID branchId) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.getMonthlyReport(principal.getTenantId(), year, month, departmentId, branchId)));
    }

    @GetMapping("/reports/monthly/export")
    @Operation(summary = "Export monthly attendance report as CSV")
    public ResponseEntity<byte[]> exportMonthlyCsv(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID branchId) {
        byte[] csv = reportService.exportMonthlyCsv(principal.getTenantId(), year, month, departmentId, branchId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=attendance-" + year + "-" + month + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
