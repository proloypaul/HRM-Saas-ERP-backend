package com.hrm.saas.domain.attendance.service;

import com.hrm.saas.domain.attendance.dto.request.AttendanceAdjustmentRequestDto;
import com.hrm.saas.domain.attendance.dto.request.ReviewAdjustmentRequest;
import com.hrm.saas.domain.attendance.dto.response.AttendanceAdjustmentResponse;
import com.hrm.saas.domain.attendance.dto.response.AttendancePeriodResponse;
import com.hrm.saas.domain.attendance.enums.AdjustmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AttendanceAdjustmentService {

    Page<AttendanceAdjustmentResponse> listAdjustments(UUID tenantId, AdjustmentStatus status, Pageable pageable);

    AttendanceAdjustmentResponse submitAdjustment(
            UUID tenantId, UUID actorUserId, AttendanceAdjustmentRequestDto request, String ipAddress);

    AttendanceAdjustmentResponse reviewAdjustment(
            UUID tenantId, UUID adjustmentId, UUID reviewerUserId, boolean canApprove,
            ReviewAdjustmentRequest request, String ipAddress);

    AttendancePeriodResponse getPeriod(UUID tenantId, int year, int month);

    AttendancePeriodResponse lockPeriod(UUID tenantId, int year, int month, UUID actorUserId);

    AttendancePeriodResponse unlockPeriod(UUID tenantId, int year, int month);
}
