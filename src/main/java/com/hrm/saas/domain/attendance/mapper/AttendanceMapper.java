package com.hrm.saas.domain.attendance.mapper;

import com.hrm.saas.domain.attendance.dto.response.AttendanceRecordResponse;
import com.hrm.saas.domain.attendance.dto.response.AttendanceSessionResponse;
import com.hrm.saas.domain.attendance.entity.AttendanceRecord;
import com.hrm.saas.domain.attendance.entity.AttendanceSession;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AttendanceMapper {

    public AttendanceSessionResponse toResponse(AttendanceSession s) {
        return AttendanceSessionResponse.builder()
                .id(s.getId())
                .checkInTime(s.getCheckInTime())
                .checkOutTime(s.getCheckOutTime())
                .checkInSource(s.getCheckInSource())
                .checkOutSource(s.getCheckOutSource())
                .workedMinutes(s.getWorkedMinutes())
                .sessionStatus(s.getSessionStatus())
                .notes(s.getNotes())
                .build();
    }

    public AttendanceRecordResponse toResponse(AttendanceRecord r, List<AttendanceSession> sessions) {
        return AttendanceRecordResponse.builder()
                .id(r.getId())
                .employeeId(r.getEmployee().getId())
                .employeeCode(r.getEmployee().getEmployeeCode())
                .employeeName(r.getEmployee().getFullName())
                .attendanceDate(r.getAttendanceDate())
                .shiftId(r.getShift() != null ? r.getShift().getId() : null)
                .shiftName(r.getShift() != null ? r.getShift().getName() : null)
                .branchId(r.getBranch() != null ? r.getBranch().getId() : null)
                .branchName(r.getBranch() != null ? r.getBranch().getName() : null)
                .timezone(r.getTimezone())
                .status(r.getStatus())
                .scheduledWorkMinutes(r.getScheduledWorkMinutes())
                .workedMinutes(r.getWorkedMinutes())
                .breakMinutes(r.getBreakMinutes())
                .lateMinutes(r.getLateMinutes())
                .earlyDepartureMinutes(r.getEarlyDepartureMinutes())
                .overtimeMinutes(r.getOvertimeMinutes())
                .checkInTime(r.getCheckInTime())
                .checkOutTime(r.getCheckOutTime())
                .isMissingCheckout(r.getIsMissingCheckout())
                .isAdjusted(r.getIsAdjusted())
                .sessions(sessions == null ? List.of() : sessions.stream().map(this::toResponse).toList())
                .build();
    }
}
