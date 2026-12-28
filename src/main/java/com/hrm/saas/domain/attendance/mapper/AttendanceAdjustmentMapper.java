package com.hrm.saas.domain.attendance.mapper;

import com.hrm.saas.domain.attendance.dto.request.AttendanceAdjustmentRequestDto;
import com.hrm.saas.domain.attendance.dto.response.AttendanceAdjustmentResponse;
import com.hrm.saas.domain.attendance.dto.response.AttendancePeriodResponse;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.enums.*;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.tenant.entity.Tenant;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Component
public class AttendanceAdjustmentMapper {

    public AttendanceAdjustmentRequest toEntity(
            AttendanceAdjustmentRequestDto req, Tenant tenant, Employee employee, AttendanceRecord record) {
        return AttendanceAdjustmentRequest.builder()
                .tenant(tenant)
                .employee(employee)
                .attendanceRecord(record)
                .attendanceDate(req.getAttendanceDate())
                .requestedCheckIn(req.getRequestedCheckIn())
                .requestedCheckOut(req.getRequestedCheckOut())
                .reason(req.getReason().trim())
                .status(AdjustmentStatus.PENDING)
                .build();
    }

    public AttendanceAdjustmentResponse toResponse(AttendanceAdjustmentRequest a) {
        return AttendanceAdjustmentResponse.builder()
                .id(a.getId())
                .employeeId(a.getEmployee().getId())
                .employeeCode(a.getEmployee().getEmployeeCode())
                .employeeName(a.getEmployee().getFullName())
                .attendanceRecordId(a.getAttendanceRecord() != null ? a.getAttendanceRecord().getId() : null)
                .attendanceDate(a.getAttendanceDate())
                .requestedCheckIn(a.getRequestedCheckIn())
                .requestedCheckOut(a.getRequestedCheckOut())
                .reason(a.getReason())
                .status(a.getStatus())
                .reviewedByUserId(a.getReviewedByUserId())
                .reviewedAt(a.getReviewedAt())
                .reviewNotes(a.getReviewNotes())
                .createdAt(a.getCreatedAt())
                .build();
    }

    public AttendancePeriodResponse toResponse(AttendancePeriod p) {
        return AttendancePeriodResponse.builder()
                .id(p.getId())
                .periodYear(p.getPeriodYear())
                .periodMonth(p.getPeriodMonth())
                .status(p.getStatus())
                .lockedAt(p.getLockedAt())
                .lockedByUserId(p.getLockedByUserId())
                .unlockedAt(p.getUnlockedAt())
                .build();
    }

    public AttendanceRecord toRecordEntity(
            Tenant tenant, Employee employee, ShiftAssignment assignment, LocalDate date, Instant now) {
        return AttendanceRecord.builder()
                .tenant(tenant)
                .employee(employee)
                .shiftAssignment(assignment)
                .shift(assignment != null ? assignment.getShift() : null)
                .attendanceDate(date)
                .status(AttendanceStatus.PRESENT)
                .scheduledWorkMinutes(assignment != null ? assignment.getShift().getStandardWorkMinutes() : 480)
                .isAdjusted(true)
                .calculatedAt(now)
                .build();
    }

    public AttendanceSession toAdjustedSessionEntity(
            Tenant tenant, AttendanceRecord record, Employee employee,
            Instant checkIn, Instant checkOut, int workedMinutes, UUID adjustmentId) {
        return AttendanceSession.builder()
                .tenant(tenant)
                .attendanceRecord(record)
                .employee(employee)
                .checkInTime(checkIn)
                .checkOutTime(checkOut)
                .checkInSource(PunchSource.MANUAL)
                .checkOutSource(checkOut != null ? PunchSource.MANUAL : null)
                .workedMinutes(workedMinutes)
                .sessionStatus(SessionStatus.ADJUSTED)
                .notes("Created via approved adjustment " + adjustmentId)
                .build();
    }

    public AttendanceEvent toEventEntity(
            Tenant tenant, Employee employee, AttendanceRecord record,
            AttendanceEventType eventType, Instant eventTime, PunchSource source,
            UUID actorUserId, String ipAddress, UUID adjustmentId) {
        return AttendanceEvent.builder()
                .tenant(tenant)
                .employee(employee)
                .attendanceRecord(record)
                .eventType(eventType)
                .eventTime(eventTime)
                .source(source)
                .actorUserId(actorUserId)
                .ipAddress(ipAddress)
                .metadata("adjustmentId=" + adjustmentId)
                .build();
    }

    public AttendancePeriod toPeriodEntity(Tenant tenant, int year, int month) {
        return AttendancePeriod.builder()
                .tenant(tenant)
                .periodYear(year)
                .periodMonth(month)
                .build();
    }
}
