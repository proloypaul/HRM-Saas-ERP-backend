package com.hrm.saas.domain.attendance.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.attendance.dto.request.AttendanceAdjustmentRequestDto;
import com.hrm.saas.domain.attendance.dto.request.ReviewAdjustmentRequest;
import com.hrm.saas.domain.attendance.dto.response.AttendanceAdjustmentResponse;
import com.hrm.saas.domain.attendance.dto.response.AttendancePeriodResponse;
import com.hrm.saas.domain.attendance.engine.AttendanceCalculationService;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.enums.*;
import com.hrm.saas.domain.attendance.mapper.AttendanceAdjustmentMapper;
import com.hrm.saas.domain.attendance.repository.*;
import com.hrm.saas.domain.attendance.service.AttendanceAdjustmentService;
import com.hrm.saas.domain.attendance.util.AttendanceTimeUtils;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.employee.repository.EmployeeRepository;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceAdjustmentServiceImpl implements AttendanceAdjustmentService {

    private final AttendanceAdjustmentRequestRepository adjustmentRepository;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceEventRepository eventRepository;
    private final AttendancePeriodRepository periodRepository;
    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final EmployeeRepository employeeRepository;
    private final TenantRepository tenantRepository;
    private final AttendanceCalculationService calculationService;
    private final AttendanceAdjustmentMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceAdjustmentResponse> listAdjustments(UUID tenantId, AdjustmentStatus status, Pageable pageable) {
        Page<AttendanceAdjustmentRequest> page = status != null
                ? adjustmentRepository.findAllByTenantIdAndStatusAndIsDeletedFalseOrderByCreatedAtDesc(tenantId, status, pageable)
                : adjustmentRepository.findAllByTenantIdAndIsDeletedFalseOrderByCreatedAtDesc(tenantId, pageable);
        return page.map(mapper::toResponse);
    }

    @Override
    @Transactional
    public AttendanceAdjustmentResponse submitAdjustment(
            UUID tenantId, UUID actorUserId, AttendanceAdjustmentRequestDto request, String ipAddress) {
        ensurePeriodNotLocked(tenantId, request.getAttendanceDate());

        Employee employee = request.getEmployeeId() != null
                ? employeeRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getEmployeeId(), tenantId)
                        .orElseThrow(() -> new AppException("Employee not found", HttpStatus.NOT_FOUND))
                : employeeRepository.findByUserIdAndTenantIdAndIsDeletedFalse(actorUserId, tenantId)
                        .orElseThrow(() -> new AppException("Employee profile not linked to current user", HttpStatus.NOT_FOUND));

        Tenant tenant = employee.getTenant();
        AttendanceRecord record = recordRepository
                .findByTenantIdAndEmployeeIdAndAttendanceDateAndIsDeletedFalse(
                        tenantId, employee.getId(), request.getAttendanceDate())
                .orElse(null);

        AttendanceAdjustmentRequest saved = adjustmentRepository.save(
                mapper.toEntity(request, tenant, employee, record));

        eventRepository.save(mapper.toEventEntity(
                tenant, employee, record, AttendanceEventType.ADJUSTMENT_REQUESTED,
                Instant.now(), PunchSource.WEB, actorUserId, ipAddress, saved.getId()));

        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AttendanceAdjustmentResponse reviewAdjustment(
            UUID tenantId, UUID adjustmentId, UUID reviewerUserId, boolean canApprove,
            ReviewAdjustmentRequest request, String ipAddress) {
        if (!canApprove) {
            throw new AppException("You are not authorized to approve or reject attendance adjustments", HttpStatus.FORBIDDEN);
        }

        AttendanceAdjustmentRequest adj = adjustmentRepository.findByIdAndTenantIdAndIsDeletedFalse(adjustmentId, tenantId)
                .orElseThrow(() -> new AppException("Adjustment request not found", HttpStatus.NOT_FOUND));

        if (adj.getStatus() != AdjustmentStatus.PENDING) {
            throw new AppException("Adjustment request has already been reviewed", HttpStatus.BAD_REQUEST);
        }

        ensurePeriodNotLocked(tenantId, adj.getAttendanceDate());

        Instant now = Instant.now();
        adj.setStatus(Boolean.TRUE.equals(request.getApprove()) ? AdjustmentStatus.APPROVED : AdjustmentStatus.REJECTED);
        adj.setReviewedByUserId(reviewerUserId);
        adj.setReviewedAt(now);
        adj.setReviewNotes(request.getReviewNotes());
        AttendanceAdjustmentRequest saved = adjustmentRepository.save(adj);

        Employee employee = adj.getEmployee();
        Tenant tenant = adj.getTenant();

        if (saved.getStatus() == AdjustmentStatus.APPROVED) {
            AttendanceRecord record = adj.getAttendanceRecord();
            if (record == null) {
                ShiftAssignment assignment = shiftAssignmentRepository
                        .findActiveAssignmentForDate(tenantId, employee.getId(), adj.getAttendanceDate())
                        .orElse(null);
                record = recordRepository.save(mapper.toRecordEntity(
                        tenant, employee, assignment, adj.getAttendanceDate(), now));
                saved.setAttendanceRecord(record);
                adjustmentRepository.save(saved);
            }

            List<AttendanceSession> sessions = sessionRepository
                    .findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(record.getId(), tenantId);

            Instant newIn = adj.getRequestedCheckIn() != null ? adj.getRequestedCheckIn() : record.getCheckInTime();
            Instant newOut = adj.getRequestedCheckOut() != null ? adj.getRequestedCheckOut() : record.getCheckOutTime();

            if (sessions.isEmpty() && newIn != null) {
                int mins = newOut != null ? (int) Math.max(0, Duration.between(newIn, newOut).toMinutes()) : 0;
                AttendanceSession createdSession = sessionRepository.save(mapper.toAdjustedSessionEntity(
                        tenant, record, employee, newIn, newOut, mins, saved.getId()));
                sessions = List.of(createdSession);
            } else if (!sessions.isEmpty()) {
                AttendanceSession first = sessions.get(0);
                if (adj.getRequestedCheckIn() != null) {
                    first.setCheckInTime(adj.getRequestedCheckIn());
                }
                if (adj.getRequestedCheckOut() != null) {
                    first.setCheckOutTime(adj.getRequestedCheckOut());
                }
                if (first.getCheckInTime() != null && first.getCheckOutTime() != null) {
                    first.setWorkedMinutes((int) Math.max(0, Duration.between(first.getCheckInTime(), first.getCheckOutTime()).toMinutes()));
                }
                first.setSessionStatus(SessionStatus.ADJUSTED);
                sessionRepository.save(first);
            }

            record.setIsAdjusted(true);
            record.setIsMissingCheckout(newOut == null);
            record.setCalculationVersion(record.getCalculationVersion() + 1);
            ZoneId tenantZone = AttendanceTimeUtils.resolveZone(tenant.getTimezone());
            calculationService.calculateAndSnapshot(record, sessions, tenantZone);

            eventRepository.save(mapper.toEventEntity(
                    tenant, employee, record, AttendanceEventType.ADJUSTMENT_APPROVED,
                    now, PunchSource.MANUAL, reviewerUserId, ipAddress, saved.getId()));
        } else {
            eventRepository.save(mapper.toEventEntity(
                    tenant, employee, adj.getAttendanceRecord(), AttendanceEventType.ADJUSTMENT_REJECTED,
                    now, PunchSource.MANUAL, reviewerUserId, ipAddress, saved.getId()));
        }

        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendancePeriodResponse getPeriod(UUID tenantId, int year, int month) {
        return periodRepository.findByTenantIdAndPeriodYearAndPeriodMonthAndIsDeletedFalse(tenantId, year, month)
                .map(mapper::toResponse)
                .orElse(AttendancePeriodResponse.builder()
                        .periodYear(year)
                        .periodMonth(month)
                        .status(AttendancePeriodStatus.OPEN)
                        .build());
    }

    @Override
    @Transactional
    public AttendancePeriodResponse lockPeriod(UUID tenantId, int year, int month, UUID actorUserId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new AppException("Tenant not found", HttpStatus.NOT_FOUND));
        AttendancePeriod period = periodRepository
                .findByTenantIdAndPeriodYearAndPeriodMonthAndIsDeletedFalse(tenantId, year, month)
                .orElseGet(() -> mapper.toPeriodEntity(tenant, year, month));

        period.setStatus(AttendancePeriodStatus.LOCKED);
        period.setLockedAt(Instant.now());
        period.setLockedByUserId(actorUserId);
        return mapper.toResponse(periodRepository.save(period));
    }

    @Override
    @Transactional
    public AttendancePeriodResponse unlockPeriod(UUID tenantId, int year, int month) {
        AttendancePeriod period = periodRepository
                .findByTenantIdAndPeriodYearAndPeriodMonthAndIsDeletedFalse(tenantId, year, month)
                .orElseThrow(() -> new AppException("Attendance period not found", HttpStatus.NOT_FOUND));

        period.setStatus(AttendancePeriodStatus.OPEN);
        period.setUnlockedAt(Instant.now());
        return mapper.toResponse(periodRepository.save(period));
    }

    private void ensurePeriodNotLocked(UUID tenantId, LocalDate date) {
        periodRepository.findByTenantIdAndPeriodYearAndPeriodMonthAndIsDeletedFalse(
                        tenantId, date.getYear(), date.getMonthValue())
                .ifPresent(period -> {
                    if (period.getStatus() == AttendancePeriodStatus.LOCKED) {
                        throw new AppException(
                                "Attendance period " + date.getYear() + "-" + date.getMonthValue() + " is locked",
                                HttpStatus.CONFLICT);
                    }
                });
    }
}
