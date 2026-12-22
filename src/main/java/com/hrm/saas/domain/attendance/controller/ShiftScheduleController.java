package com.hrm.saas.domain.attendance.controller;

import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.attendance.dto.request.ShiftAssignmentRequest;
import com.hrm.saas.domain.attendance.dto.request.ShiftRequest;
import com.hrm.saas.domain.attendance.dto.request.WorkScheduleRequest;
import com.hrm.saas.domain.attendance.dto.response.ShiftAssignmentResponse;
import com.hrm.saas.domain.attendance.dto.response.ShiftResponse;
import com.hrm.saas.domain.attendance.dto.response.WorkScheduleResponse;
import com.hrm.saas.domain.attendance.service.ShiftScheduleService;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance - Shifts & Schedules", description = "Manage shifts, work schedules, and employee shift assignments")
public class ShiftScheduleController {

    private final ShiftScheduleService shiftScheduleService;

    @GetMapping("/shifts")
    @Operation(summary = "List shifts with pagination and filters")
    public ResponseEntity<ApiResponse<Page<ShiftResponse>>> listShifts(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean isActive,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.listShifts(principal.getTenantId(), search, isActive, pageable)));
    }

    @PostMapping("/shifts")
    @Operation(summary = "Create a new shift")
    public ResponseEntity<ApiResponse<ShiftResponse>> createShift(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ShiftRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.createShift(principal.getTenantId(), request), "Shift created"));
    }

    @PutMapping("/shifts/{shiftId}")
    @Operation(summary = "Update a shift (creates a new immutable ShiftVersion)")
    public ResponseEntity<ApiResponse<ShiftResponse>> updateShift(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID shiftId,
            @Valid @RequestBody ShiftRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.updateShift(principal.getTenantId(), shiftId, request), "Shift updated"));
    }

    @DeleteMapping("/shifts/{shiftId}")
    @Operation(summary = "Soft delete a shift")
    public ResponseEntity<ApiResponse<Void>> deleteShift(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID shiftId) {
        shiftScheduleService.deleteShift(principal.getTenantId(), shiftId);
        return ResponseEntity.ok(ApiResponse.success(null, "Shift deleted"));
    }

    @GetMapping("/schedules")
    @Operation(summary = "List work schedules")
    public ResponseEntity<ApiResponse<List<WorkScheduleResponse>>> listSchedules(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.listWorkSchedules(principal.getTenantId())));
    }

    @PostMapping("/schedules")
    @Operation(summary = "Create a work schedule")
    public ResponseEntity<ApiResponse<WorkScheduleResponse>> createSchedule(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WorkScheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.createWorkSchedule(principal.getTenantId(), request), "Work schedule created"));
    }

    @PutMapping("/schedules/{scheduleId}")
    @Operation(summary = "Update a work schedule")
    public ResponseEntity<ApiResponse<WorkScheduleResponse>> updateSchedule(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID scheduleId,
            @Valid @RequestBody WorkScheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.updateWorkSchedule(principal.getTenantId(), scheduleId, request), "Work schedule updated"));
    }

    @DeleteMapping("/schedules/{scheduleId}")
    @Operation(summary = "Delete a work schedule")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID scheduleId) {
        shiftScheduleService.deleteWorkSchedule(principal.getTenantId(), scheduleId);
        return ResponseEntity.ok(ApiResponse.success(null, "Work schedule deleted"));
    }

    @GetMapping("/assignments/employee/{employeeId}")
    @Operation(summary = "List shift assignments for an employee")
    public ResponseEntity<ApiResponse<List<ShiftAssignmentResponse>>> listEmployeeAssignments(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.listEmployeeAssignments(principal.getTenantId(), employeeId)));
    }

    @PostMapping("/assignments")
    @Operation(summary = "Assign a shift/schedule to an employee")
    public ResponseEntity<ApiResponse<ShiftAssignmentResponse>> assignShift(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ShiftAssignmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shiftScheduleService.assignShift(principal.getTenantId(), request, principal.getUserId()),
                "Shift assigned"));
    }

    @DeleteMapping("/assignments/{assignmentId}")
    @Operation(summary = "Deactivate a shift assignment")
    public ResponseEntity<ApiResponse<Void>> deactivateAssignment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID assignmentId) {
        shiftScheduleService.deactivateAssignment(principal.getTenantId(), assignmentId);
        return ResponseEntity.ok(ApiResponse.success(null, "Shift assignment deactivated"));
    }
}
