package com.hrm.saas.domain.attendance.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.attendance.dto.request.CheckInRequest;
import com.hrm.saas.domain.attendance.dto.request.CheckOutRequest;
import com.hrm.saas.domain.attendance.dto.response.AttendanceRecordResponse;
import com.hrm.saas.domain.attendance.engine.AttendanceCalculationService;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.enums.AttendanceEventType;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import com.hrm.saas.domain.attendance.enums.PunchSource;
import com.hrm.saas.domain.attendance.enums.SessionStatus;
import com.hrm.saas.domain.attendance.mapper.AttendanceMapper;
import com.hrm.saas.domain.attendance.repository.*;
import com.hrm.saas.domain.attendance.service.AttendanceCoreService;
import com.hrm.saas.domain.attendance.service.TimezoneService;
import com.hrm.saas.domain.attendance.util.AttendanceTimeUtils;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.employee.repository.EmployeeRepository;
import com.hrm.saas.domain.organization.entity.Branch;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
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
public class AttendanceCoreServiceImpl implements AttendanceCoreService {

        private final AttendanceRecordRepository recordRepository;
        private final AttendanceSessionRepository sessionRepository;
        private final AttendanceEventRepository eventRepository;
        private final AttendancePolicyRepository policyRepository;
        private final ShiftAssignmentRepository shiftAssignmentRepository;
        private final EmployeeRepository employeeRepository;
        private final TenantRepository tenantRepository;
        private final AttendanceMapper mapper;
        private final AttendanceCalculationService calculationService;
        private final TimezoneService timezoneService;

        @Override
        @Transactional
        public AttendanceRecordResponse checkIn(
                        UUID tenantId, UUID actorUserId, boolean canManageOthers, CheckInRequest request,
                        String ipAddress) {
                Employee employee = resolveTargetEmployee(tenantId, actorUserId, canManageOthers,
                                request != null ? request.getEmployeeId() : null);

                if (request != null && request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
                        var existingSession = sessionRepository
                                        .findByTenantIdAndEmployeeIdAndIdempotencyKeyAndIsDeletedFalse(
                                                        tenantId, employee.getId(), request.getIdempotencyKey().trim());
                        if (existingSession.isPresent()) {
                                AttendanceRecord existingRecord = existingSession.get().getAttendanceRecord();
                                List<AttendanceSession> sessions = sessionRepository
                                                .findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
                                                                existingRecord.getId(), tenantId);
                                return mapper.toResponse(existingRecord, sessions);
                        }
                }

                Tenant tenant = tenantRepository.findById(tenantId)
                                .orElseThrow(() -> new AppException("Tenant not found", HttpStatus.NOT_FOUND));

                if (sessionRepository.existsByTenantIdAndEmployeeIdAndSessionStatusAndIsDeletedFalse(
                                tenantId, employee.getId(), SessionStatus.OPEN)) {
                        throw new AppException("Employee already has an open check-in session", HttpStatus.BAD_REQUEST);
                }

                Branch effectiveBranch = employee.getBranch();
                ZoneId tenantZone = timezoneService.resolveEffectiveZone(effectiveBranch, tenant);
                Instant now = timezoneService.getCurrentInstant();
                LocalDate attendanceDate = AttendanceTimeUtils.getLocalDate(now, tenantZone);

                UUID branchId = effectiveBranch != null ? effectiveBranch.getId() : null;
                AttendancePolicy policy = (branchId != null
                                ? policyRepository
                                                .findByTenantIdAndBranchIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(
                                                                tenantId, branchId)
                                : java.util.Optional.<AttendancePolicy>empty())
                                .or(() -> policyRepository
                                                .findByTenantIdAndBranchIsNullAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(
                                                                tenantId))
                                .orElse(null);
                boolean allowMultiple = policy != null && Boolean.TRUE.equals(policy.getAllowMultipleCheckIns());

                AttendanceRecord record = recordRepository
                                .findByTenantIdAndEmployeeIdAndAttendanceDateAndIsDeletedFalse(tenantId,
                                                employee.getId(), attendanceDate)
                                .orElse(null);

                if (record != null && !allowMultiple && record.getCheckInTime() != null) {
                        throw new AppException("Duplicate check-in is not allowed for today", HttpStatus.BAD_REQUEST);
                }

                ShiftAssignment assignment = shiftAssignmentRepository
                                .findActiveAssignmentForDate(tenantId, employee.getId(), attendanceDate)
                                .orElse(null);

                if (record == null) {
                        record = AttendanceRecord.builder()
                                        .tenant(tenant)
                                        .employee(employee)
                                        .shiftAssignment(assignment)
                                        .shift(assignment != null ? assignment.getShift() : null)
                                        .branch(effectiveBranch)
                                        .timezone(tenantZone.getId())
                                        .attendanceDate(attendanceDate)
                                        .status(AttendanceStatus.PRESENT)
                                        .scheduledWorkMinutes(assignment != null
                                                        ? assignment.getShift().getStandardWorkMinutes()
                                                        : 480)
                                        .checkInTime(now)
                                        .isMissingCheckout(true)
                                        .calculatedAt(now)
                                        .build();
                        record = recordRepository.save(record);
                } else {
                        if (record.getCheckInTime() == null) {
                                record.setCheckInTime(now);
                        }
                        record.setIsMissingCheckout(true);
                        record = recordRepository.save(record);
                }

                PunchSource source = request != null && request.getSource() != null ? request.getSource()
                                : PunchSource.WEB;
                String idempotencyKey = (request != null && request.getIdempotencyKey() != null
                                && !request.getIdempotencyKey().isBlank())
                                                ? request.getIdempotencyKey().trim()
                                                : null;

                AttendanceSession session;
                try {
                        session = sessionRepository.save(AttendanceSession.builder()
                                        .tenant(tenant)
                                        .attendanceRecord(record)
                                        .employee(employee)
                                        .checkInTime(now)
                                        .checkInSource(source)
                                        .checkInIp(ipAddress)
                                        .checkInLatitude(request != null ? request.getLatitude() : null)
                                        .checkInLongitude(request != null ? request.getLongitude() : null)
                                        .sessionStatus(SessionStatus.OPEN)
                                        .notes(request != null ? request.getNotes() : null)
                                        .idempotencyKey(idempotencyKey)
                                        .build());
                } catch (DataIntegrityViolationException ex) {
                        if (idempotencyKey != null) {
                                var existing = sessionRepository
                                                .findByTenantIdAndEmployeeIdAndIdempotencyKeyAndIsDeletedFalse(
                                                                tenantId, employee.getId(), idempotencyKey);
                                if (existing.isPresent()) {
                                        AttendanceRecord existingRecord = existing.get().getAttendanceRecord();
                                        List<AttendanceSession> sessions = sessionRepository
                                                        .findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
                                                                        existingRecord.getId(), tenantId);
                                        return mapper.toResponse(existingRecord, sessions);
                                }
                        }
                        throw new AppException("Employee already has an open check-in session", HttpStatus.CONFLICT);
                }

                eventRepository.save(AttendanceEvent.builder()
                                .tenant(tenant)
                                .employee(employee)
                                .attendanceRecord(record)
                                .attendanceSession(session)
                                .eventType(AttendanceEventType.CHECK_IN)
                                .eventTime(now)
                                .source(source)
                                .actorUserId(actorUserId)
                                .ipAddress(ipAddress)
                                .build());

                List<AttendanceSession> sessions = sessionRepository
                                .findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
                                                record.getId(), tenantId);
                return mapper.toResponse(record, sessions);
        }

        @Override
        @Transactional
        public AttendanceRecordResponse checkOut(
                        UUID tenantId, UUID actorUserId, boolean canManageOthers, CheckOutRequest request,
                        String ipAddress) {
                Employee employee = resolveTargetEmployee(tenantId, actorUserId, canManageOthers,
                                request != null ? request.getEmployeeId() : null);

                AttendanceSession openSession = sessionRepository
                                .findOpenSessionsForUpdate(tenantId, employee.getId(), SessionStatus.OPEN,
                                                PageRequest.of(0, 1))
                                .stream()
                                .findFirst()
                                .orElseThrow(() -> new AppException("No open check-in session found",
                                                HttpStatus.BAD_REQUEST));

                Instant now = Instant.now();
                int sessionMinutes = (int) Math.max(0, Duration.between(openSession.getCheckInTime(), now).toMinutes());
                PunchSource source = request != null && request.getSource() != null ? request.getSource()
                                : PunchSource.WEB;

                openSession.setCheckOutTime(now);
                openSession.setCheckOutSource(source);
                openSession.setCheckOutIp(ipAddress);
                openSession.setCheckOutLatitude(request != null ? request.getLatitude() : null);
                openSession.setCheckOutLongitude(request != null ? request.getLongitude() : null);
                openSession.setWorkedMinutes(sessionMinutes);
                openSession.setSessionStatus(SessionStatus.CLOSED);
                sessionRepository.save(openSession);

                AttendanceRecord record = openSession.getAttendanceRecord();
                List<AttendanceSession> sessions = sessionRepository
                                .findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
                                                record.getId(), tenantId);

                record.setIsMissingCheckout(false);
                ZoneId recordZone = timezoneService.getBranchZone(
                                record.getTimezone() != null ? record.getTimezone() : record.getTenant().getTimezone());
                calculationService.calculateAndSnapshot(record, sessions, recordZone);

                eventRepository.save(AttendanceEvent.builder()
                                .tenant(record.getTenant())
                                .employee(employee)
                                .attendanceRecord(record)
                                .attendanceSession(openSession)
                                .eventType(AttendanceEventType.CHECK_OUT)
                                .eventTime(now)
                                .source(source)
                                .actorUserId(actorUserId)
                                .ipAddress(ipAddress)
                                .build());

                return mapper.toResponse(record, sessions);
        }

        @Override
        @Transactional(readOnly = true)
        public AttendanceRecordResponse getMyToday(UUID tenantId, UUID actorUserId) {
                Employee employee = employeeRepository.findByUserIdAndTenantIdAndIsDeletedFalse(actorUserId, tenantId)
                                .orElseThrow(() -> new AppException("Employee profile not linked to current user",
                                                HttpStatus.NOT_FOUND));
                Tenant tenant = tenantRepository.findById(tenantId)
                                .orElseThrow(() -> new AppException("Tenant not found", HttpStatus.NOT_FOUND));

                LocalDate today = AttendanceTimeUtils.getLocalDate(Instant.now(),
                                AttendanceTimeUtils.resolveZone(tenant.getTimezone()));
                AttendanceRecord record = recordRepository
                                .findByTenantIdAndEmployeeIdAndAttendanceDateAndIsDeletedFalse(tenantId,
                                                employee.getId(), today)
                                .orElse(null);

                if (record == null) {
                        return null;
                }
                List<AttendanceSession> sessions = sessionRepository
                                .findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
                                                record.getId(), tenantId);
                return mapper.toResponse(record, sessions);
        }

        private Employee resolveTargetEmployee(UUID tenantId, UUID actorUserId, boolean canManageOthers,
                        UUID requestedEmployeeId) {
                if (requestedEmployeeId != null) {
                        Employee target = employeeRepository
                                        .findByIdAndTenantIdAndIsDeletedFalse(requestedEmployeeId, tenantId)
                                        .orElseThrow(() -> new AppException("Employee not found",
                                                        HttpStatus.NOT_FOUND));
                        if (!canManageOthers && !actorUserId.equals(target.getUserId())) {
                                throw new AppException(
                                                "You are not authorized to record attendance for another employee",
                                                HttpStatus.FORBIDDEN);
                        }
                        return target;
                }
                return employeeRepository.findByUserIdAndTenantIdAndIsDeletedFalse(actorUserId, tenantId)
                                .orElseThrow(() -> new AppException("Employee profile not linked to current user",
                                                HttpStatus.NOT_FOUND));
        }
}
