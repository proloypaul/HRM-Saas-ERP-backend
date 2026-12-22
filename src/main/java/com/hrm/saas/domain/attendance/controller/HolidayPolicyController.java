package com.hrm.saas.domain.attendance.controller;

import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.attendance.dto.request.*;
import com.hrm.saas.domain.attendance.dto.response.*;
import com.hrm.saas.domain.attendance.service.HolidayPolicyService;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance - Holidays & Policies", description = "Manage holiday calendars, holidays, attendance policies, and overtime policies")
public class HolidayPolicyController {

    private final HolidayPolicyService holidayPolicyService;

    @GetMapping("/holiday-calendars")
    @Operation(summary = "List holiday calendars")
    public ResponseEntity<ApiResponse<List<HolidayCalendarResponse>>> listCalendars(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(holidayPolicyService.listCalendars(principal.getTenantId())));
    }

    @PostMapping("/holiday-calendars")
    @Operation(summary = "Create a holiday calendar")
    public ResponseEntity<ApiResponse<HolidayCalendarResponse>> createCalendar(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody HolidayCalendarRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.createCalendar(principal.getTenantId(), request), "Holiday calendar created"));
    }

    @GetMapping("/holiday-calendars/{calendarId}/holidays")
    @Operation(summary = "List holidays in a calendar")
    public ResponseEntity<ApiResponse<List<HolidayResponse>>> listHolidays(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID calendarId) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.listHolidays(principal.getTenantId(), calendarId)));
    }

    @PostMapping("/holidays")
    @Operation(summary = "Create a holiday")
    public ResponseEntity<ApiResponse<HolidayResponse>> createHoliday(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody HolidayRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.createHoliday(principal.getTenantId(), request), "Holiday created"));
    }

    @DeleteMapping("/holidays/{holidayId}")
    @Operation(summary = "Delete a holiday")
    public ResponseEntity<ApiResponse<Void>> deleteHoliday(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID holidayId) {
        holidayPolicyService.deleteHoliday(principal.getTenantId(), holidayId);
        return ResponseEntity.ok(ApiResponse.success(null, "Holiday deleted"));
    }

    @PostMapping("/holiday-assignments")
    @Operation(summary = "Assign a holiday calendar to a branch or department")
    public ResponseEntity<ApiResponse<Void>> assignCalendar(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody HolidayAssignmentRequest request) {
        holidayPolicyService.assignCalendar(principal.getTenantId(), request);
        return ResponseEntity.ok(ApiResponse.success(null, "Holiday calendar assigned"));
    }

    @GetMapping("/attendance-policies")
    @Operation(summary = "List attendance policies")
    public ResponseEntity<ApiResponse<List<AttendancePolicyResponse>>> listAttendancePolicies(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.listAttendancePolicies(principal.getTenantId())));
    }

    @PostMapping("/attendance-policies")
    @Operation(summary = "Create an attendance policy")
    public ResponseEntity<ApiResponse<AttendancePolicyResponse>> createAttendancePolicy(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AttendancePolicyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.createAttendancePolicy(principal.getTenantId(), request),
                "Attendance policy created"));
    }

    @PutMapping("/attendance-policies/{policyId}")
    @Operation(summary = "Update an attendance policy")
    public ResponseEntity<ApiResponse<AttendancePolicyResponse>> updateAttendancePolicy(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID policyId,
            @Valid @RequestBody AttendancePolicyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.updateAttendancePolicy(principal.getTenantId(), policyId, request),
                "Attendance policy updated"));
    }

    @GetMapping("/overtime-policies")
    @Operation(summary = "List overtime policies")
    public ResponseEntity<ApiResponse<List<OvertimePolicyResponse>>> listOvertimePolicies(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.listOvertimePolicies(principal.getTenantId())));
    }

    @PostMapping("/overtime-policies")
    @Operation(summary = "Create an overtime policy")
    public ResponseEntity<ApiResponse<OvertimePolicyResponse>> createOvertimePolicy(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OvertimePolicyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.createOvertimePolicy(principal.getTenantId(), request),
                "Overtime policy created"));
    }

    @PutMapping("/overtime-policies/{policyId}")
    @Operation(summary = "Update an overtime policy")
    public ResponseEntity<ApiResponse<OvertimePolicyResponse>> updateOvertimePolicy(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID policyId,
            @Valid @RequestBody OvertimePolicyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                holidayPolicyService.updateOvertimePolicy(principal.getTenantId(), policyId, request),
                "Overtime policy updated"));
    }
}
