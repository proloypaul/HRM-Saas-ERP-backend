package com.hrm.saas.domain.attendance.service;

import com.hrm.saas.domain.attendance.dto.request.CheckInRequest;
import com.hrm.saas.domain.attendance.dto.request.CheckOutRequest;
import com.hrm.saas.domain.attendance.dto.response.AttendanceRecordResponse;

import java.util.UUID;

public interface AttendanceCoreService {

    AttendanceRecordResponse checkIn(UUID tenantId, UUID actorUserId, boolean canManageOthers, CheckInRequest request, String ipAddress);

    AttendanceRecordResponse checkOut(UUID tenantId, UUID actorUserId, boolean canManageOthers, CheckOutRequest request, String ipAddress);

    AttendanceRecordResponse getMyToday(UUID tenantId, UUID actorUserId);
}
