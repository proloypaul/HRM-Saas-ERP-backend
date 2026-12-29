package com.hrm.saas.domain.attendance.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.attendance.dto.request.*;
import com.hrm.saas.domain.attendance.dto.response.*;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.mapper.HolidayPolicyMapper;
import com.hrm.saas.domain.attendance.repository.*;
import com.hrm.saas.domain.attendance.service.HolidayPolicyService;
import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.organization.entity.Department;
import com.hrm.saas.domain.organization.repository.BranchRepository;
import com.hrm.saas.domain.organization.repository.DepartmentRepository;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HolidayPolicyServiceImpl implements HolidayPolicyService {

    private final HolidayCalendarRepository calendarRepository;
    private final HolidayRepository holidayRepository;
    private final HolidayAssignmentRepository assignmentRepository;
    private final AttendancePolicyRepository attendancePolicyRepository;
    private final OvertimePolicyRepository overtimePolicyRepository;
    private final BranchRepository branchRepository;
    private final DepartmentRepository departmentRepository;
    private final TenantRepository tenantRepository;
    private final HolidayPolicyMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<HolidayCalendarResponse> listCalendars(UUID tenantId) {
        return calendarRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public HolidayCalendarResponse createCalendar(UUID tenantId, HolidayCalendarRequest request) {
        Tenant tenant = getTenantOrThrow(tenantId);
        String code = request.getCode().trim().toUpperCase();
        if (calendarRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Holiday calendar code already exists: " + code, HttpStatus.CONFLICT);
        }
        return mapper.toResponse(calendarRepository.save(mapper.toEntity(request, tenant, code)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HolidayResponse> listHolidays(UUID tenantId, UUID calendarId) {
        return holidayRepository
                .findAllByHolidayCalendarIdAndTenantIdAndIsDeletedFalseOrderByHolidayDateAsc(calendarId, tenantId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public HolidayResponse createHoliday(UUID tenantId, HolidayRequest request) {
        Tenant tenant = getTenantOrThrow(tenantId);
        HolidayCalendar calendar = calendarRepository
                .findByIdAndTenantIdAndIsDeletedFalse(request.getHolidayCalendarId(), tenantId)
                .orElseThrow(() -> new AppException("Holiday calendar not found", HttpStatus.NOT_FOUND));

        return mapper.toResponse(holidayRepository.save(mapper.toEntity(request, tenant, calendar)));
    }

    @Override
    @Transactional
    public void deleteHoliday(UUID tenantId, UUID holidayId) {
        Holiday holiday = holidayRepository.findByIdAndTenantIdAndIsDeletedFalse(holidayId, tenantId)
                .orElseThrow(() -> new AppException("Holiday not found", HttpStatus.NOT_FOUND));
        holiday.setIsDeleted(true);
        holiday.setDeletedAt(Instant.now());
        holidayRepository.save(holiday);
    }

    @Override
    @Transactional
    public void assignCalendar(UUID tenantId, HolidayAssignmentRequest request) {
        Tenant tenant = getTenantOrThrow(tenantId);
        HolidayCalendar calendar = calendarRepository
                .findByIdAndTenantIdAndIsDeletedFalse(request.getHolidayCalendarId(), tenantId)
                .orElseThrow(() -> new AppException("Holiday calendar not found", HttpStatus.NOT_FOUND));

        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;
        Department department = request.getDepartmentId() != null
                ? departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getDepartmentId(), tenantId)
                        .orElseThrow(() -> new AppException("Department not found", HttpStatus.NOT_FOUND))
                : null;

        assignmentRepository.save(mapper.toEntity(tenant, calendar, branch, department));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendancePolicyResponse> listAttendancePolicies(UUID tenantId) {
        return attendancePolicyRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AttendancePolicyResponse createAttendancePolicy(UUID tenantId, AttendancePolicyRequest request) {
        Tenant tenant = getTenantOrThrow(tenantId);
        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;
        return mapper.toResponse(attendancePolicyRepository.save(mapper.toEntity(request, tenant, branch)));
    }

    @Override
    @Transactional
    public AttendancePolicyResponse updateAttendancePolicy(UUID tenantId, UUID policyId, AttendancePolicyRequest request) {
        AttendancePolicy policy = attendancePolicyRepository.findByIdAndTenantIdAndIsDeletedFalse(policyId, tenantId)
                .orElseThrow(() -> new AppException("Attendance policy not found", HttpStatus.NOT_FOUND));

        if (request.getName() != null && !request.getName().isBlank()) policy.setName(request.getName().trim());
        if (request.getIsDefault() != null) policy.setIsDefault(request.getIsDefault());
        if (request.getAllowMultipleCheckIns() != null) policy.setAllowMultipleCheckIns(request.getAllowMultipleCheckIns());
        if (request.getRequireGeoLocation() != null) policy.setRequireGeoLocation(request.getRequireGeoLocation());
        if (request.getRequireApprovalForAdjustment() != null) policy.setRequireApprovalForAdjustment(request.getRequireApprovalForAdjustment());
        if (request.getAutoCheckoutHours() != null) policy.setAutoCheckoutHours(request.getAutoCheckoutHours());
        if (request.getLateCalculationEnabled() != null) policy.setLateCalculationEnabled(request.getLateCalculationEnabled());
        if (request.getEarlyDepartureCalculationEnabled() != null) policy.setEarlyDepartureCalculationEnabled(request.getEarlyDepartureCalculationEnabled());
        if (request.getHalfDayThresholdMinutes() != null) policy.setHalfDayThresholdMinutes(request.getHalfDayThresholdMinutes());
        if (request.getAbsentThresholdMinutes() != null) policy.setAbsentThresholdMinutes(request.getAbsentThresholdMinutes());
        if (request.getRoundingStrategy() != null) policy.setRoundingStrategy(request.getRoundingStrategy());
        if (request.getIsActive() != null) policy.setIsActive(request.getIsActive());

        return mapper.toResponse(attendancePolicyRepository.save(policy));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OvertimePolicyResponse> listOvertimePolicies(UUID tenantId) {
        return overtimePolicyRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public OvertimePolicyResponse createOvertimePolicy(UUID tenantId, OvertimePolicyRequest request) {
        Tenant tenant = getTenantOrThrow(tenantId);
        Branch branch = request.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND))
                : null;
        return mapper.toResponse(overtimePolicyRepository.save(mapper.toEntity(request, tenant, branch)));
    }

    @Override
    @Transactional
    public OvertimePolicyResponse updateOvertimePolicy(UUID tenantId, UUID policyId, OvertimePolicyRequest request) {
        OvertimePolicy policy = overtimePolicyRepository.findByIdAndTenantIdAndIsDeletedFalse(policyId, tenantId)
                .orElseThrow(() -> new AppException("Overtime policy not found", HttpStatus.NOT_FOUND));

        if (request.getName() != null && !request.getName().isBlank()) policy.setName(request.getName().trim());
        if (request.getCalculationType() != null) policy.setCalculationType(request.getCalculationType());
        if (request.getDailyThresholdMinutes() != null) policy.setDailyThresholdMinutes(request.getDailyThresholdMinutes());
        if (request.getWeeklyThresholdMinutes() != null) policy.setWeeklyThresholdMinutes(request.getWeeklyThresholdMinutes());
        if (request.getMaxDailyOvertimeMinutes() != null) policy.setMaxDailyOvertimeMinutes(request.getMaxDailyOvertimeMinutes());
        if (request.getMaxWeeklyOvertimeMinutes() != null) policy.setMaxWeeklyOvertimeMinutes(request.getMaxWeeklyOvertimeMinutes());
        if (request.getRoundingIncrementMinutes() != null) policy.setRoundingIncrementMinutes(request.getRoundingIncrementMinutes());
        if (request.getRoundingMode() != null) policy.setRoundingMode(request.getRoundingMode());
        if (request.getIsApprovalRequired() != null) policy.setIsApprovalRequired(request.getIsApprovalRequired());
        if (request.getIsDefault() != null) policy.setIsDefault(request.getIsDefault());
        if (request.getIsActive() != null) policy.setIsActive(request.getIsActive());

        return mapper.toResponse(overtimePolicyRepository.save(policy));
    }

    private Tenant getTenantOrThrow(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new AppException("Tenant not found", HttpStatus.NOT_FOUND));
    }
}
