package com.hrm.saas.domain.attendance.controller;

import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.attendance.dto.request.CheckInRequest;
import com.hrm.saas.domain.attendance.dto.request.CheckOutRequest;
import com.hrm.saas.domain.attendance.dto.response.AttendanceRecordResponse;
import com.hrm.saas.domain.attendance.service.AttendanceCoreService;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance - Core", description = "Employee check-in, check-out, and daily status")
public class AttendanceController {

    private final AttendanceCoreService attendanceCoreService;

    @PostMapping("/check-in")
    @Operation(summary = "Record employee check-in")
    public ResponseEntity<ApiResponse<AttendanceRecordResponse>> checkIn(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody(required = false) CheckInRequest request,
            HttpServletRequest httpRequest) {
        boolean canManageOthers = Boolean.TRUE.equals(principal.getIsOwner())
                || (principal.getPermissions() != null && principal.getPermissions().contains("ATTENDANCE_MANAGE"));
        return ResponseEntity.ok(ApiResponse.success(
                attendanceCoreService.checkIn(
                        principal.getTenantId(),
                        principal.getUserId(),
                        canManageOthers,
                        request,
                        httpRequest.getRemoteAddr()),
                "Checked in successfully"));
    }

    @PostMapping("/check-out")
    @Operation(summary = "Record employee check-out")
    public ResponseEntity<ApiResponse<AttendanceRecordResponse>> checkOut(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody(required = false) CheckOutRequest request,
            HttpServletRequest httpRequest) {
        boolean canManageOthers = Boolean.TRUE.equals(principal.getIsOwner())
                || (principal.getPermissions() != null && principal.getPermissions().contains("ATTENDANCE_MANAGE"));
        return ResponseEntity.ok(ApiResponse.success(
                attendanceCoreService.checkOut(
                        principal.getTenantId(),
                        principal.getUserId(),
                        canManageOthers,
                        request,
                        httpRequest.getRemoteAddr()),
                "Checked out successfully"));
    }

    @GetMapping("/my-today")
    @Operation(summary = "Get current employee's attendance record for today")
    public ResponseEntity<ApiResponse<AttendanceRecordResponse>> getMyToday(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                attendanceCoreService.getMyToday(principal.getTenantId(), principal.getUserId())));
    }
}
