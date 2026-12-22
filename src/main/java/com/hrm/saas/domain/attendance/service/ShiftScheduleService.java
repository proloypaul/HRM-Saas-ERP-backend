package com.hrm.saas.domain.attendance.service;

import com.hrm.saas.domain.attendance.dto.request.ShiftAssignmentRequest;
import com.hrm.saas.domain.attendance.dto.request.ShiftRequest;
import com.hrm.saas.domain.attendance.dto.request.WorkScheduleRequest;
import com.hrm.saas.domain.attendance.dto.response.ShiftAssignmentResponse;
import com.hrm.saas.domain.attendance.dto.response.ShiftResponse;
import com.hrm.saas.domain.attendance.dto.response.WorkScheduleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ShiftScheduleService {

    Page<ShiftResponse> listShifts(UUID tenantId, String search, Boolean isActive, Pageable pageable);

    ShiftResponse createShift(UUID tenantId, ShiftRequest request);

    ShiftResponse updateShift(UUID tenantId, UUID shiftId, ShiftRequest request);

    void deleteShift(UUID tenantId, UUID shiftId);

    List<WorkScheduleResponse> listWorkSchedules(UUID tenantId);

    WorkScheduleResponse createWorkSchedule(UUID tenantId, WorkScheduleRequest request);

    WorkScheduleResponse updateWorkSchedule(UUID tenantId, UUID scheduleId, WorkScheduleRequest request);

    void deleteWorkSchedule(UUID tenantId, UUID scheduleId);

    List<ShiftAssignmentResponse> listEmployeeAssignments(UUID tenantId, UUID employeeId);

    ShiftAssignmentResponse assignShift(UUID tenantId, ShiftAssignmentRequest request, UUID actorUserId);

    void deactivateAssignment(UUID tenantId, UUID assignmentId);
}
