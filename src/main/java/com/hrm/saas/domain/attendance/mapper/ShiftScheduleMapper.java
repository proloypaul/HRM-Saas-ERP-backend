package com.hrm.saas.domain.attendance.mapper;

import com.hrm.saas.domain.attendance.dto.request.ShiftAssignmentRequest;
import com.hrm.saas.domain.attendance.dto.request.ShiftRequest;
import com.hrm.saas.domain.attendance.dto.request.WorkScheduleRequest;
import com.hrm.saas.domain.attendance.dto.response.ShiftAssignmentResponse;
import com.hrm.saas.domain.attendance.dto.response.ShiftResponse;
import com.hrm.saas.domain.attendance.dto.response.WorkScheduleResponse;
import com.hrm.saas.domain.attendance.entity.Shift;
import com.hrm.saas.domain.attendance.entity.ShiftAssignment;
import com.hrm.saas.domain.attendance.entity.WorkSchedule;
import com.hrm.saas.domain.attendance.entity.WorkScheduleDay;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.tenant.entity.Tenant;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class ShiftScheduleMapper {

    public Shift toEntity(ShiftRequest request, Tenant tenant, Branch branch, String normalizedCode, boolean overnight) {
        return Shift.builder()
                .tenant(tenant)
                .branch(branch)
                .code(normalizedCode)
                .name(request.getName().trim())
                .description(request.getDescription())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .isOvernight(overnight)
                .breakMinutes(request.getBreakMinutes())
                .graceInMinutes(request.getGraceInMinutes())
                .graceOutMinutes(request.getGraceOutMinutes())
                .standardWorkMinutes(request.getStandardWorkMinutes())
                .currentVersion(1)
                .isActive(request.getIsActive())
                .build();
    }

    public ShiftResponse toResponse(Shift s) {
        return ShiftResponse.builder()
                .id(s.getId())
                .branchId(s.getBranch() != null ? s.getBranch().getId() : null)
                .branchName(s.getBranch() != null ? s.getBranch().getName() : null)
                .code(s.getCode())
                .name(s.getName())
                .description(s.getDescription())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .isOvernight(s.getIsOvernight())
                .breakMinutes(s.getBreakMinutes())
                .graceInMinutes(s.getGraceInMinutes())
                .graceOutMinutes(s.getGraceOutMinutes())
                .standardWorkMinutes(s.getStandardWorkMinutes())
                .currentVersion(s.getCurrentVersion())
                .isActive(s.getIsActive())
                .build();
    }

    public WorkSchedule toEntity(WorkScheduleRequest request, Tenant tenant, Branch branch, String normalizedCode) {
        return WorkSchedule.builder()
                .tenant(tenant)
                .branch(branch)
                .code(normalizedCode)
                .name(request.getName().trim())
                .description(request.getDescription())
                .isDefault(request.getIsDefault())
                .isActive(request.getIsActive())
                .build();
    }

    public WorkScheduleResponse toResponse(WorkSchedule ws, List<WorkScheduleDay> days) {
        return WorkScheduleResponse.builder()
                .id(ws.getId())
                .branchId(ws.getBranch() != null ? ws.getBranch().getId() : null)
                .branchName(ws.getBranch() != null ? ws.getBranch().getName() : null)
                .code(ws.getCode())
                .name(ws.getName())
                .description(ws.getDescription())
                .isDefault(ws.getIsDefault())
                .isActive(ws.getIsActive())
                .days(days.stream().map(d -> WorkScheduleResponse.WorkScheduleDayResponse.builder()
                        .id(d.getId())
                        .dayOfWeek(d.getDayOfWeek())
                        .isWorkingDay(d.getIsWorkingDay())
                        .shiftId(d.getShift() != null ? d.getShift().getId() : null)
                        .shiftName(d.getShift() != null ? d.getShift().getName() : null)
                        .scheduledStartTime(d.getScheduledStartTime())
                        .scheduledEndTime(d.getScheduledEndTime())
                        .breakMinutes(d.getBreakMinutes())
                        .build()).toList())
                .build();
    }

    public ShiftAssignment toEntity(
            ShiftAssignmentRequest request, Tenant tenant, Employee employee,
            Shift shift, WorkSchedule schedule, UUID actorUserId) {
        return ShiftAssignment.builder()
                .tenant(tenant)
                .employee(employee)
                .shift(shift)
                .workSchedule(schedule)
                .effectiveFrom(request.getEffectiveFrom())
                .effectiveTo(request.getEffectiveTo())
                .assignmentType(request.getAssignmentType())
                .isActive(true)
                .assignedByUserId(actorUserId)
                .build();
    }

    public ShiftAssignmentResponse toResponse(ShiftAssignment sa) {
        return ShiftAssignmentResponse.builder()
                .id(sa.getId())
                .employeeId(sa.getEmployee().getId())
                .employeeName(sa.getEmployee().getFullName())
                .employeeCode(sa.getEmployee().getEmployeeCode())
                .shiftId(sa.getShift().getId())
                .shiftName(sa.getShift().getName())
                .workScheduleId(sa.getWorkSchedule() != null ? sa.getWorkSchedule().getId() : null)
                .workScheduleName(sa.getWorkSchedule() != null ? sa.getWorkSchedule().getName() : null)
                .effectiveFrom(sa.getEffectiveFrom())
                .effectiveTo(sa.getEffectiveTo())
                .assignmentType(sa.getAssignmentType())
                .isActive(sa.getIsActive())
                .build();
    }
}
