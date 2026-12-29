package com.hrm.saas.domain.attendance.mapper;

import com.hrm.saas.domain.attendance.dto.request.*;
import com.hrm.saas.domain.attendance.dto.response.*;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.organization.entity.Department;
import com.hrm.saas.domain.tenant.entity.Tenant;
import org.springframework.stereotype.Component;

@Component
public class HolidayPolicyMapper {

    public HolidayCalendar toEntity(HolidayCalendarRequest req, Tenant tenant, String code) {
        return HolidayCalendar.builder()
                .tenant(tenant)
                .code(code)
                .name(req.getName().trim())
                .description(req.getDescription())
                .isDefault(req.getIsDefault())
                .isActive(req.getIsActive())
                .build();
    }

    public HolidayCalendarResponse toResponse(HolidayCalendar hc) {
        return HolidayCalendarResponse.builder()
                .id(hc.getId())
                .code(hc.getCode())
                .name(hc.getName())
                .description(hc.getDescription())
                .isDefault(hc.getIsDefault())
                .isActive(hc.getIsActive())
                .build();
    }

    public Holiday toEntity(HolidayRequest req, Tenant tenant, HolidayCalendar calendar) {
        return Holiday.builder()
                .tenant(tenant)
                .holidayCalendar(calendar)
                .name(req.getName().trim())
                .holidayDate(req.getHolidayDate())
                .holidayType(req.getHolidayType())
                .isRecurring(req.getIsRecurring())
                .description(req.getDescription())
                .isActive(req.getIsActive())
                .build();
    }

    public HolidayResponse toResponse(Holiday h) {
        return HolidayResponse.builder()
                .id(h.getId())
                .holidayCalendarId(h.getHolidayCalendar().getId())
                .name(h.getName())
                .holidayDate(h.getHolidayDate())
                .holidayType(h.getHolidayType())
                .isRecurring(h.getIsRecurring())
                .description(h.getDescription())
                .isActive(h.getIsActive())
                .build();
    }

    public HolidayAssignment toEntity(Tenant tenant, HolidayCalendar calendar, Branch branch, Department department) {
        return HolidayAssignment.builder()
                .tenant(tenant)
                .holidayCalendar(calendar)
                .branch(branch)
                .department(department)
                .build();
    }

    public AttendancePolicy toEntity(AttendancePolicyRequest req, Tenant tenant, Branch branch) {
        return AttendancePolicy.builder()
                .tenant(tenant)
                .branch(branch)
                .name(req.getName().trim())
                .isDefault(req.getIsDefault())
                .allowMultipleCheckIns(req.getAllowMultipleCheckIns())
                .requireGeoLocation(req.getRequireGeoLocation())
                .requireApprovalForAdjustment(req.getRequireApprovalForAdjustment())
                .autoCheckoutHours(req.getAutoCheckoutHours())
                .lateCalculationEnabled(req.getLateCalculationEnabled())
                .earlyDepartureCalculationEnabled(req.getEarlyDepartureCalculationEnabled())
                .halfDayThresholdMinutes(req.getHalfDayThresholdMinutes())
                .absentThresholdMinutes(req.getAbsentThresholdMinutes())
                .roundingStrategy(req.getRoundingStrategy())
                .isActive(req.getIsActive())
                .build();
    }

    public AttendancePolicyResponse toResponse(AttendancePolicy ap) {
        return AttendancePolicyResponse.builder()
                .id(ap.getId())
                .branchId(ap.getBranch() != null ? ap.getBranch().getId() : null)
                .branchName(ap.getBranch() != null ? ap.getBranch().getName() : null)
                .name(ap.getName())
                .isDefault(ap.getIsDefault())
                .allowMultipleCheckIns(ap.getAllowMultipleCheckIns())
                .requireGeoLocation(ap.getRequireGeoLocation())
                .requireApprovalForAdjustment(ap.getRequireApprovalForAdjustment())
                .autoCheckoutHours(ap.getAutoCheckoutHours())
                .lateCalculationEnabled(ap.getLateCalculationEnabled())
                .earlyDepartureCalculationEnabled(ap.getEarlyDepartureCalculationEnabled())
                .halfDayThresholdMinutes(ap.getHalfDayThresholdMinutes())
                .absentThresholdMinutes(ap.getAbsentThresholdMinutes())
                .roundingStrategy(ap.getRoundingStrategy())
                .isActive(ap.getIsActive())
                .build();
    }

    public OvertimePolicy toEntity(OvertimePolicyRequest req, Tenant tenant, Branch branch) {
        return OvertimePolicy.builder()
                .tenant(tenant)
                .branch(branch)
                .name(req.getName().trim())
                .calculationType(req.getCalculationType())
                .dailyThresholdMinutes(req.getDailyThresholdMinutes())
                .weeklyThresholdMinutes(req.getWeeklyThresholdMinutes())
                .maxDailyOvertimeMinutes(req.getMaxDailyOvertimeMinutes())
                .maxWeeklyOvertimeMinutes(req.getMaxWeeklyOvertimeMinutes())
                .roundingIncrementMinutes(req.getRoundingIncrementMinutes())
                .roundingMode(req.getRoundingMode())
                .isApprovalRequired(req.getIsApprovalRequired())
                .isDefault(req.getIsDefault())
                .isActive(req.getIsActive())
                .build();
    }

    public OvertimePolicyResponse toResponse(OvertimePolicy op) {
        return OvertimePolicyResponse.builder()
                .id(op.getId())
                .branchId(op.getBranch() != null ? op.getBranch().getId() : null)
                .branchName(op.getBranch() != null ? op.getBranch().getName() : null)
                .name(op.getName())
                .calculationType(op.getCalculationType())
                .dailyThresholdMinutes(op.getDailyThresholdMinutes())
                .weeklyThresholdMinutes(op.getWeeklyThresholdMinutes())
                .maxDailyOvertimeMinutes(op.getMaxDailyOvertimeMinutes())
                .maxWeeklyOvertimeMinutes(op.getMaxWeeklyOvertimeMinutes())
                .roundingIncrementMinutes(op.getRoundingIncrementMinutes())
                .roundingMode(op.getRoundingMode())
                .isApprovalRequired(op.getIsApprovalRequired())
                .isDefault(op.getIsDefault())
                .isActive(op.getIsActive())
                .build();
    }
}
