package com.hrm.saas.domain.attendance.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.attendance.dto.request.ShiftAssignmentRequest;
import com.hrm.saas.domain.attendance.dto.request.ShiftRequest;
import com.hrm.saas.domain.attendance.dto.request.WorkScheduleRequest;
import com.hrm.saas.domain.attendance.dto.response.ShiftAssignmentResponse;
import com.hrm.saas.domain.attendance.dto.response.ShiftResponse;
import com.hrm.saas.domain.attendance.dto.response.WorkScheduleResponse;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.mapper.ShiftScheduleMapper;
import com.hrm.saas.domain.attendance.repository.*;
import com.hrm.saas.domain.attendance.service.ShiftScheduleService;
import com.hrm.saas.domain.attendance.specification.ShiftSpecification;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.employee.repository.EmployeeRepository;
import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.organization.repository.BranchRepository;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShiftScheduleServiceImpl implements ShiftScheduleService {

    private final ShiftRepository shiftRepository;
    private final ShiftVersionRepository shiftVersionRepository;
    private final WorkScheduleRepository workScheduleRepository;
    private final WorkScheduleDayRepository workScheduleDayRepository;
    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final EmployeeRepository employeeRepository;
    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;
    private final ShiftScheduleMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ShiftResponse> listShifts(UUID tenantId, String search, Boolean isActive, Pageable pageable) {
        return shiftRepository.findAll(ShiftSpecification.filterShifts(tenantId, search, isActive), pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional
    public ShiftResponse createShift(UUID tenantId, ShiftRequest request) {
        Tenant tenant = getTenantOrThrow(tenantId);
        String code = request.getCode().trim().toUpperCase();
        if (shiftRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Shift code already exists: " + code, HttpStatus.CONFLICT);
        }

        boolean overnight = !request.getEndTime().isAfter(request.getStartTime());
        Branch branch = resolveBranch(tenantId, request.getBranchId());
        Shift shift = mapper.toEntity(request, tenant, branch, code, overnight);

        Shift saved = shiftRepository.save(shift);
        saveShiftVersion(tenant, saved, 1);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ShiftResponse updateShift(UUID tenantId, UUID shiftId, ShiftRequest request) {
        Shift shift = shiftRepository.findByIdAndTenantIdAndIsDeletedFalse(shiftId, tenantId)
                .orElseThrow(() -> new AppException("Shift not found", HttpStatus.NOT_FOUND));

        String newCode = request.getCode() != null ? request.getCode().trim().toUpperCase() : shift.getCode();
        if (!shift.getCode().equalsIgnoreCase(newCode)
                && shiftRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, newCode)) {
            throw new AppException("Shift code already exists: " + newCode, HttpStatus.CONFLICT);
        }

        if (request.getCode() != null && !request.getCode().isBlank()) {
            shift.setCode(newCode);
        }
        if (request.getName() != null && !request.getName().isBlank()) {
            shift.setName(request.getName().trim());
        }
        if (request.getDescription() != null) {
            shift.setDescription(request.getDescription());
        }
        if (request.getStartTime() != null) {
            shift.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            shift.setEndTime(request.getEndTime());
        }
        boolean overnight = !shift.getEndTime().isAfter(shift.getStartTime());
        int nextVersion = shift.getCurrentVersion() + 1;

        shift.setIsOvernight(overnight);
        if (request.getBreakMinutes() != null) {
            shift.setBreakMinutes(request.getBreakMinutes());
        }
        if (request.getGraceInMinutes() != null) {
            shift.setGraceInMinutes(request.getGraceInMinutes());
        }
        if (request.getGraceOutMinutes() != null) {
            shift.setGraceOutMinutes(request.getGraceOutMinutes());
        }
        if (request.getStandardWorkMinutes() != null) {
            shift.setStandardWorkMinutes(request.getStandardWorkMinutes());
        }
        shift.setCurrentVersion(nextVersion);
        if (request.getIsActive() != null) {
            shift.setIsActive(request.getIsActive());
        }

        Shift saved = shiftRepository.save(shift);
        saveShiftVersion(shift.getTenant(), saved, nextVersion);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteShift(UUID tenantId, UUID shiftId) {
        Shift shift = shiftRepository.findByIdAndTenantIdAndIsDeletedFalse(shiftId, tenantId)
                .orElseThrow(() -> new AppException("Shift not found", HttpStatus.NOT_FOUND));
        shift.setIsDeleted(true);
        shift.setDeletedAt(Instant.now());
        shiftRepository.save(shift);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkScheduleResponse> listWorkSchedules(UUID tenantId) {
        Map<UUID, List<WorkScheduleDay>> daysBySchedule = workScheduleDayRepository
                .findAllByTenantIdWithShift(tenantId)
                .stream()
                .collect(Collectors.groupingBy(d -> d.getWorkSchedule().getId()));

        return workScheduleRepository.findAllByTenantIdAndIsDeletedFalseOrderByNameAsc(tenantId)
                .stream()
                .map(ws -> mapper.toResponse(ws, daysBySchedule.getOrDefault(ws.getId(), List.of())))
                .toList();
    }

    @Override
    @Transactional
    public WorkScheduleResponse createWorkSchedule(UUID tenantId, WorkScheduleRequest request) {
        Tenant tenant = getTenantOrThrow(tenantId);
        String code = request.getCode().trim().toUpperCase();
        if (workScheduleRepository.existsByTenantIdAndCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Work schedule code already exists: " + code, HttpStatus.CONFLICT);
        }

        WorkSchedule schedule = mapper.toEntity(request, tenant, resolveBranch(tenantId, request.getBranchId()), code);
        WorkSchedule saved = workScheduleRepository.save(schedule);
        List<WorkScheduleDay> days = saveScheduleDays(tenant, saved, request.getDays());
        return mapper.toResponse(saved, days);
    }

    @Override
    @Transactional
    public WorkScheduleResponse updateWorkSchedule(UUID tenantId, UUID scheduleId, WorkScheduleRequest request) {
        WorkSchedule schedule = workScheduleRepository.findByIdAndTenantIdAndIsDeletedFalse(scheduleId, tenantId)
                .orElseThrow(() -> new AppException("Work schedule not found", HttpStatus.NOT_FOUND));

        if (request.getName() != null && !request.getName().isBlank()) {
            schedule.setName(request.getName().trim());
        }
        if (request.getDescription() != null) {
            schedule.setDescription(request.getDescription());
        }
        if (request.getIsDefault() != null) {
            schedule.setIsDefault(request.getIsDefault());
        }
        if (request.getIsActive() != null) {
            schedule.setIsActive(request.getIsActive());
        }
        WorkSchedule saved = workScheduleRepository.save(schedule);

        List<WorkScheduleDay> days;
        if (request.getDays() != null) {
            workScheduleDayRepository.deleteAllByWorkScheduleIdAndTenantId(scheduleId, tenantId);
            days = saveScheduleDays(schedule.getTenant(), saved, request.getDays());
        } else {
            days = workScheduleDayRepository.findAllByWorkScheduleIdAndTenantIdAndIsDeletedFalse(scheduleId, tenantId);
        }
        return mapper.toResponse(saved, days);
    }

    @Override
    @Transactional
    public void deleteWorkSchedule(UUID tenantId, UUID scheduleId) {
        WorkSchedule schedule = workScheduleRepository.findByIdAndTenantIdAndIsDeletedFalse(scheduleId, tenantId)
                .orElseThrow(() -> new AppException("Work schedule not found", HttpStatus.NOT_FOUND));
        schedule.setIsDeleted(true);
        schedule.setDeletedAt(Instant.now());
        workScheduleRepository.save(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShiftAssignmentResponse> listEmployeeAssignments(UUID tenantId, UUID employeeId) {
        return shiftAssignmentRepository
                .findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByEffectiveFromDesc(employeeId, tenantId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ShiftAssignmentResponse assignShift(UUID tenantId, ShiftAssignmentRequest request, UUID actorUserId) {
        if (request.getEffectiveTo() != null && request.getEffectiveTo().isBefore(request.getEffectiveFrom())) {
            throw new AppException("Effective end date cannot be before start date", HttpStatus.BAD_REQUEST);
        }

        if (shiftAssignmentRepository.existsOverlappingAssignment(
                tenantId, request.getEmployeeId(), request.getEffectiveFrom(), request.getEffectiveTo(), null)) {
            throw new AppException("Employee already has an overlapping active shift assignment", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        Employee employee = employeeRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getEmployeeId(), tenantId)
                .orElseThrow(() -> new AppException("Employee not found", HttpStatus.NOT_FOUND));
        Shift shift = shiftRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getShiftId(), tenantId)
                .orElseThrow(() -> new AppException("Shift not found", HttpStatus.NOT_FOUND));

        WorkSchedule schedule = null;
        if (request.getWorkScheduleId() != null) {
            schedule = workScheduleRepository
                    .findByIdAndTenantIdAndIsDeletedFalse(request.getWorkScheduleId(), tenantId)
                    .orElseThrow(() -> new AppException("Work schedule not found", HttpStatus.NOT_FOUND));
        }

        ShiftAssignment assignment = mapper.toEntity(request, tenant, employee, shift, schedule, actorUserId);

        return mapper.toResponse(shiftAssignmentRepository.save(assignment));
    }

    @Override
    @Transactional
    public void deactivateAssignment(UUID tenantId, UUID assignmentId) {
        ShiftAssignment assignment = shiftAssignmentRepository.findById(assignmentId)
                .filter(a -> a.getTenant().getId().equals(tenantId) && !a.getIsDeleted())
                .orElseThrow(() -> new AppException("Shift assignment not found", HttpStatus.NOT_FOUND));
        assignment.setIsActive(false);
        shiftAssignmentRepository.save(assignment);
    }

    private void saveShiftVersion(Tenant tenant, Shift shift, int versionNumber) {
        shiftVersionRepository.save(ShiftVersion.builder()
                .tenant(tenant)
                .shift(shift)
                .versionNumber(versionNumber)
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .isOvernight(shift.getIsOvernight())
                .breakMinutes(shift.getBreakMinutes())
                .graceInMinutes(shift.getGraceInMinutes())
                .graceOutMinutes(shift.getGraceOutMinutes())
                .standardWorkMinutes(shift.getStandardWorkMinutes())
                .effectiveFrom(LocalDate.now())
                .build());
    }

    private List<WorkScheduleDay> saveScheduleDays(
            Tenant tenant, WorkSchedule schedule, List<WorkScheduleRequest.WorkScheduleDayRequest> dayRequests) {
        if (dayRequests == null || dayRequests.isEmpty()) {
            return List.of();
        }
        return dayRequests.stream().map(req -> {
            Shift dayShift = req.getShiftId() != null
                    ? shiftRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getShiftId(), tenant.getId())
                            .orElse(null)
                    : null;
            return workScheduleDayRepository.save(WorkScheduleDay.builder()
                    .tenant(tenant)
                    .workSchedule(schedule)
                    .dayOfWeek(req.getDayOfWeek())
                    .isWorkingDay(req.getIsWorkingDay())
                    .shift(dayShift)
                    .scheduledStartTime(req.getScheduledStartTime())
                    .scheduledEndTime(req.getScheduledEndTime())
                    .breakMinutes(req.getBreakMinutes())
                    .build());
        }).toList();
    }

    private Tenant getTenantOrThrow(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new AppException("Tenant not found", HttpStatus.NOT_FOUND));
    }

    private Branch resolveBranch(UUID tenantId, UUID branchId) {
        if (branchId == null) {
            return null;
        }
        return branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)
                .orElseThrow(() -> new AppException("Branch not found", HttpStatus.NOT_FOUND));
    }
}
