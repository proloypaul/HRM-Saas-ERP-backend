package com.hrm.saas.domain.attendance.engine;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import com.hrm.saas.domain.attendance.enums.SessionStatus;
import com.hrm.saas.domain.attendance.repository.*;
import com.hrm.saas.domain.attendance.util.AttendanceTimeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceCalculationService {

    private final AttendancePolicyRepository attendancePolicyRepository;
    private final OvertimePolicyRepository overtimePolicyRepository;
    private final AttendanceCalculationSnapshotRepository snapshotRepository;
    private final AttendanceRecordRepository recordRepository;
    private final OvertimeCalculator overtimeCalculator;
    private final AttendanceStatusResolver statusResolver;
    private final ObjectMapper objectMapper;

    @Transactional
    public AttendanceCalculationResult calculateAndSnapshot(
            AttendanceRecord record, List<AttendanceSession> sessions, ZoneId tenantZone) {
        UUID tenantId = record.getTenant().getId();
        UUID branchId = record.getEmployee().getBranch() != null ? record.getEmployee().getBranch().getId() : null;

        AttendancePolicy attPolicy = (branchId != null
                ? attendancePolicyRepository.findByTenantIdAndBranchIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(tenantId, branchId)
                : java.util.Optional.<AttendancePolicy>empty())
                .or(() -> attendancePolicyRepository.findByTenantIdAndBranchIsNullAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(tenantId))
                .orElse(null);

        OvertimePolicy otPolicy = (branchId != null
                ? overtimePolicyRepository.findByTenantIdAndBranchIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(tenantId, branchId)
                : java.util.Optional.<OvertimePolicy>empty())
                .or(() -> overtimePolicyRepository.findByTenantIdAndBranchIsNullAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(tenantId))
                .orElse(null);
        return calculateAndSnapshot(record, sessions, tenantZone, attPolicy, otPolicy, false, false);
    }

    @Transactional
    public AttendanceCalculationResult calculateAndSnapshot(
            AttendanceRecord record,
            List<AttendanceSession> sessions,
            ZoneId tenantZone,
            AttendancePolicy attPolicy,
            OvertimePolicy otPolicy,
            boolean isHoliday,
            boolean isWeekend) {

        Shift shift = record.getShift();
        LocalDate date = record.getAttendanceDate();

        int standardWorkMinutes = shift != null ? shift.getStandardWorkMinutes() : 480;
        int breakMinutes = shift != null ? shift.getBreakMinutes() : 0;
        int graceIn = shift != null ? shift.getGraceInMinutes() : 15;
        int graceOut = shift != null ? shift.getGraceOutMinutes() : 0;

        Instant scheduledStart = shift != null
                ? AttendanceTimeUtils.toUtcInstant(date, shift.getStartTime(), tenantZone)
                : null;
        Instant scheduledEnd = shift != null
                ? AttendanceTimeUtils.resolveShiftEnd(date, shift.getEndTime(), Boolean.TRUE.equals(shift.getIsOvernight()), tenantZone)
                : null;

        Instant actualIn = sessions.stream()
                .map(AttendanceSession::getCheckInTime)
                .min(Instant::compareTo)
                .orElse(record.getCheckInTime());

        Instant actualOut = sessions.stream()
                .map(AttendanceSession::getCheckOutTime)
                .filter(Objects::nonNull)
                .max(Instant::compareTo)
                .orElse(record.getCheckOutTime());

        boolean hasOpenSession = sessions.stream().anyMatch(s -> s.getSessionStatus() == SessionStatus.OPEN);
        int netWorkedMinutes = Math.max(0, sessions.stream().mapToInt(AttendanceSession::getWorkedMinutes).sum());

        int lateMinutes = 0;
        if (scheduledStart != null && actualIn != null
                && (attPolicy == null || Boolean.TRUE.equals(attPolicy.getLateCalculationEnabled()))) {
            long diff = Duration.between(scheduledStart.plusSeconds(graceIn * 60L), actualIn).toMinutes();
            lateMinutes = (int) Math.max(0, diff);
        }

        int earlyDepartureMinutes = 0;
        if (scheduledEnd != null && actualOut != null
                && (attPolicy == null || Boolean.TRUE.equals(attPolicy.getEarlyDepartureCalculationEnabled()))) {
            long diff = Duration.between(actualOut, scheduledEnd.minusSeconds(graceOut * 60L)).toMinutes();
            earlyDepartureMinutes = (int) Math.max(0, diff);
        }

        int overtimeMinutes = overtimeCalculator.calculateDailyOvertime(netWorkedMinutes, standardWorkMinutes, otPolicy);
        AttendanceStatus status = statusResolver.resolve(
                netWorkedMinutes, lateMinutes, isHoliday, isWeekend, hasOpenSession, attPolicy);

        Instant now = Instant.now();
        record.setStatus(status);
        record.setScheduledWorkMinutes(standardWorkMinutes);
        record.setWorkedMinutes(netWorkedMinutes);
        record.setBreakMinutes(breakMinutes);
        record.setLateMinutes(lateMinutes);
        record.setEarlyDepartureMinutes(earlyDepartureMinutes);
        record.setOvertimeMinutes(overtimeMinutes);
        record.setCheckInTime(actualIn);
        record.setCheckOutTime(actualOut);
        record.setCalculatedAt(now);
        recordRepository.save(record);

        AttendanceCalculationInputs inputs = AttendanceCalculationInputs.builder()
                .timezone(tenantZone.getId())
                .shiftId(shift != null ? shift.getId() : null)
                .shiftVersion(shift != null ? shift.getCurrentVersion() : null)
                .attendancePolicyId(attPolicy != null ? attPolicy.getId() : null)
                .overtimePolicyId(otPolicy != null ? otPolicy.getId() : null)
                .standardWorkMinutes(standardWorkMinutes)
                .graceInMinutes(graceIn)
                .graceOutMinutes(graceOut)
                .sessions(sessions.stream().map(s -> AttendanceCalculationInputs.SessionInput.builder()
                        .sessionId(s.getId())
                        .checkInTime(s.getCheckInTime())
                        .checkOutTime(s.getCheckOutTime())
                        .workedMinutes(s.getWorkedMinutes())
                        .build()).toList())
                .build();

        AttendanceCalculationResult result = new AttendanceCalculationResult(
                date, status, standardWorkMinutes, netWorkedMinutes, breakMinutes,
                lateMinutes, earlyDepartureMinutes, overtimeMinutes,
                scheduledStart, scheduledEnd, actualIn, actualOut);

        snapshotRepository.save(AttendanceCalculationSnapshot.builder()
                .tenant(record.getTenant())
                .attendanceRecord(record)
                .shiftVersion(shift != null ? shift.getCurrentVersion() : null)
                .tenantTimezone(tenantZone.getId())
                .scheduledStart(scheduledStart)
                .scheduledEnd(scheduledEnd)
                .standardWorkMinutes(standardWorkMinutes)
                .appliedGraceInMinutes(graceIn)
                .appliedGraceOutMinutes(graceOut)
                .calculationVersion(record.getCalculationVersion())
                .calculationInputs(toJson(inputs))
                .calculationResults(toJson(result))
                .calculatedAt(now)
                .build());

        return result;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return value.toString();
        }
    }
}
