package com.hrm.saas.domain.attendance.engine;

import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceCalculationService {

    private final AttendancePolicyRepository attendancePolicyRepository;
    private final OvertimePolicyRepository overtimePolicyRepository;
    private final AttendanceCalculationSnapshotRepository snapshotRepository;
    private final AttendanceRecordRepository recordRepository;
    private final OvertimeCalculator overtimeCalculator;

    @Transactional
    public AttendanceCalculationResult calculateAndSnapshot(
            AttendanceRecord record, List<AttendanceSession> sessions, ZoneId tenantZone) {

        UUID tenantId = record.getTenant().getId();
        AttendancePolicy attPolicy = attendancePolicyRepository
                .findByTenantIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(tenantId)
                .orElse(null);
        OvertimePolicy otPolicy = overtimePolicyRepository
                .findByTenantIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(tenantId)
                .orElse(null);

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
                .filter(java.util.Objects::nonNull)
                .max(Instant::compareTo)
                .orElse(record.getCheckOutTime());

        int totalSessionMinutes = sessions.stream().mapToInt(AttendanceSession::getWorkedMinutes).sum();
        int netWorkedMinutes = Math.max(0, totalSessionMinutes);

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

        AttendanceStatus status = resolveStatus(netWorkedMinutes, lateMinutes, attPolicy);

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
                .calculationInputs("sessions=" + sessions.size() + ",netWorked=" + netWorkedMinutes)
                .calculationResults("status=" + status + ",late=" + lateMinutes + ",ot=" + overtimeMinutes)
                .calculatedAt(now)
                .build());

        return new AttendanceCalculationResult(
                date, status, standardWorkMinutes, netWorkedMinutes, breakMinutes,
                lateMinutes, earlyDepartureMinutes, overtimeMinutes,
                scheduledStart, scheduledEnd, actualIn, actualOut);
    }

    private AttendanceStatus resolveStatus(int workedMinutes, int lateMinutes, AttendancePolicy policy) {
        int absentThreshold = policy != null ? policy.getAbsentThresholdMinutes() : 120;
        int halfDayThreshold = policy != null ? policy.getHalfDayThresholdMinutes() : 240;

        if (workedMinutes < absentThreshold) {
            return AttendanceStatus.ABSENT;
        }
        if (workedMinutes < halfDayThreshold) {
            return AttendanceStatus.HALF_DAY;
        }
        if (lateMinutes > 0) {
            return AttendanceStatus.LATE;
        }
        return AttendanceStatus.PRESENT;
    }
}
