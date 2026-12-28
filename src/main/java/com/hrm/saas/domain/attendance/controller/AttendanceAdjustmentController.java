package com.hrm.saas.domain.attendance.controller;

import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.attendance.dto.request.AttendanceAdjustmentRequestDto;
import com.hrm.saas.domain.attendance.dto.request.ReviewAdjustmentRequest;
import com.hrm.saas.domain.attendance.dto.response.AttendanceAdjustmentResponse;
import com.hrm.saas.domain.attendance.dto.response.AttendancePeriodResponse;
import com.hrm.saas.domain.attendance.enums.AdjustmentStatus;
import com.hrm.saas.domain.attendance.service.AttendanceAdjustmentService;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance - Adjustments & Periods", description = "Manage attendance adjustment requests, approvals, and payroll period locks")
public class AttendanceAdjustmentController {

    private final AttendanceAdjustmentService adjustmentService;

    @GetMapping("/adjustments")
    @Operation(summary = "List attendance adjustment requests")
    public ResponseEntity<ApiResponse<Page<AttendanceAdjustmentResponse>>> listAdjustments(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) AdjustmentStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                adjustmentService.listAdjustments(principal.getTenantId(), status, pageable)));
    }

    @PostMapping("/adjustments")
    @Operation(summary = "Submit an attendance adjustment request")
    public ResponseEntity<ApiResponse<AttendanceAdjustmentResponse>> submitAdjustment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AttendanceAdjustmentRequestDto request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.success(
                adjustmentService.submitAdjustment(
                        principal.getTenantId(),
                        principal.getUserId(),
                        request,
                        httpRequest.getRemoteAddr()),
                "Adjustment request submitted"));
    }

    @PostMapping("/adjustments/{adjustmentId}/review")
    @Operation(summary = "Approve or reject an attendance adjustment request")
    public ResponseEntity<ApiResponse<AttendanceAdjustmentResponse>> reviewAdjustment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID adjustmentId,
            @Valid @RequestBody ReviewAdjustmentRequest request,
            HttpServletRequest httpRequest) {
        boolean canApprove = Boolean.TRUE.equals(principal.getIsOwner())
                || (principal.getPermissions() != null && principal.getPermissions().contains("ATTENDANCE_APPROVE"));
        return ResponseEntity.ok(ApiResponse.success(
                adjustmentService.reviewAdjustment(
                        principal.getTenantId(),
                        adjustmentId,
                        principal.getUserId(),
                        canApprove,
                        request,
                        httpRequest.getRemoteAddr()),
                "Adjustment request reviewed"));
    }

    @GetMapping("/periods/{year}/{month}")
    @Operation(summary = "Get attendance period lock status")
    public ResponseEntity<ApiResponse<AttendancePeriodResponse>> getPeriod(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable int year,
            @PathVariable int month) {
        return ResponseEntity.ok(ApiResponse.success(
                adjustmentService.getPeriod(principal.getTenantId(), year, month)));
    }

    @PostMapping("/periods/{year}/{month}/lock")
    @Operation(summary = "Lock an attendance period for payroll")
    public ResponseEntity<ApiResponse<AttendancePeriodResponse>> lockPeriod(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable int year,
            @PathVariable int month) {
        return ResponseEntity.ok(ApiResponse.success(
                adjustmentService.lockPeriod(principal.getTenantId(), year, month, principal.getUserId()),
                "Attendance period locked"));
    }

    @PostMapping("/periods/{year}/{month}/unlock")
    @Operation(summary = "Unlock an attendance period")
    public ResponseEntity<ApiResponse<AttendancePeriodResponse>> unlockPeriod(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable int year,
            @PathVariable int month) {
        return ResponseEntity.ok(ApiResponse.success(
                adjustmentService.unlockPeriod(principal.getTenantId(), year, month),
                "Attendance period unlocked"));
    }
}
