package com.hrm.saas.domain.attendance.automation;

import com.hrm.saas.domain.attendance.engine.AttendanceCalculationService;
import com.hrm.saas.domain.attendance.entity.*;
import com.hrm.saas.domain.attendance.enums.AttendanceEventType;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import com.hrm.saas.domain.attendance.enums.PunchSource;
import com.hrm.saas.domain.attendance.enums.SessionStatus;
import com.hrm.saas.domain.attendance.repository.*;
import com.hrm.saas.domain.attendance.service.TimezoneService;
import com.hrm.saas.domain.attendance.util.AttendanceTimeUtils;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.employee.repository.EmployeeRepository;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.enums.TenantStatus;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceAutomationService {

    private final TenantRepository tenantRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendancePolicyRepository policyRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceEventRepository eventRepository;
    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final WorkScheduleDayRepository scheduleDayRepository;
    private final HolidayCalendarRepository holidayCalendarRepository;
    private final HolidayRepository holidayRepository;
    private final AttendanceCalculationService calculationService;
    private final TimezoneService timezoneService;

    @Transactional
    public void processAutoCheckoutsForTenant(Tenant tenant) {
        UUID tenantId = tenant.getId();
        AttendancePolicy policy = policyRepository
                .findByTenantIdAndIsDefaultTrueAndIsActiveTrueAndIsDeletedFalse(tenantId)
                .orElse(null);

        int autoCheckoutHours = (policy != null && policy.getAutoCheckoutHours() != null)
                ? policy.getAutoCheckoutHours()
                : 12;

        Instant cutoff = Instant.now().minus(Duration.ofHours(autoCheckoutHours));
        List<AttendanceSession> openSessions = sessionRepository
                .findAllByTenantIdAndSessionStatusAndIsDeletedFalse(tenantId, SessionStatus.OPEN);

        ZoneId tenantZone = AttendanceTimeUtils.resolveZone(tenant.getTimezone());
        Instant now = Instant.now();

        for (AttendanceSession session : openSessions) {
            if (session.getCheckInTime().isBefore(cutoff)) {
                Instant autoOut = session.getCheckInTime().plus(Duration.ofHours(autoCheckoutHours));
                int worked = (int) Duration.between(session.getCheckInTime(), autoOut).toMinutes();

                session.setCheckOutTime(autoOut);
                session.setCheckOutSource(PunchSource.SYSTEM);
                session.setWorkedMinutes(worked);
                session.setSessionStatus(SessionStatus.AUTO_CLOSED);
                sessionRepository.save(session);

                AttendanceRecord record = session.getAttendanceRecord();
                record.setIsMissingCheckout(true);
                List<AttendanceSession> allSessions = sessionRepository
                        .findAllByAttendanceRecordIdAndTenantIdAndIsDeletedFalseOrderByCheckInTimeAsc(
                                record.getId(), tenantId);

                ZoneId recordZone = timezoneService.getBranchZone(
                        record.getTimezone() != null ? record.getTimezone() : tenantZone.getId());
                calculationService.calculateAndSnapshot(record, allSessions, recordZone);

                eventRepository.save(AttendanceEvent.builder()
                        .tenant(tenant)
                        .employee(session.getEmployee())
                        .attendanceRecord(record)
                        .attendanceSession(session)
                        .eventType(AttendanceEventType.AUTO_CHECKOUT)
                        .eventTime(now)
                        .source(PunchSource.SYSTEM)
                        .metadata("autoCheckoutHours=" + autoCheckoutHours)
                        .build());

                log.info("Auto-checked out session {} for employee {} in tenant {}",
                        session.getId(), session.getEmployee().getId(), tenantId);
            }
        }
    }

    @Transactional
    public void generateDailyMissingAttendanceForTenant(Tenant tenant) {
        UUID tenantId = tenant.getId();
        ZoneId tenantZone = AttendanceTimeUtils.resolveZone(tenant.getTimezone());
        LocalDate targetDate = AttendanceTimeUtils.getLocalDate(Instant.now(), tenantZone).minusDays(1);

        Set<UUID> existingEmployeeIds = recordRepository
                .findAllByTenantIdAndAttendanceDateAndIsDeletedFalse(tenantId, targetDate)
                .stream()
                .map(r -> r.getEmployee().getId())
                .collect(Collectors.toSet());

        List<Employee> activeEmployees = employeeRepository.findAllByTenantIdAndIsDeletedFalse(tenantId)
                .stream()
                .filter(e -> e.getStatus() == EmployeeStatus.ACTIVE || e.getStatus() == EmployeeStatus.PROBATION)
                .filter(e -> !existingEmployeeIds.contains(e.getId()))
                .toList();

        if (activeEmployees.isEmpty()) {
            return;
        }

        HolidayCalendar defaultCalendar = holidayCalendarRepository
                .findByTenantIdAndIsDefaultTrueAndIsDeletedFalse(tenantId)
                .orElse(null);
        boolean isHoliday = defaultCalendar != null && !holidayRepository
                .findAllByHolidayCalendarIdAndHolidayDateAndTenantIdAndIsActiveTrueAndIsDeletedFalse(
                        defaultCalendar.getId(), targetDate, tenantId)
                .isEmpty();

        Instant now = Instant.now();
        for (Employee emp : activeEmployees) {
            ShiftAssignment assignment = shiftAssignmentRepository
                    .findActiveAssignmentForDate(tenantId, emp.getId(), targetDate)
                    .orElse(null);

            boolean isWeekend = false;
            if (assignment != null && assignment.getWorkSchedule() != null) {
                isWeekend = scheduleDayRepository
                        .findByWorkScheduleIdAndDayOfWeekAndTenantIdAndIsDeletedFalse(
                                assignment.getWorkSchedule().getId(), targetDate.getDayOfWeek(), tenantId)
                        .map(day -> !Boolean.TRUE.equals(day.getIsWorkingDay()))
                        .orElse(false);
            }

            AttendanceStatus status = isHoliday
                    ? AttendanceStatus.HOLIDAY
                    : (isWeekend ? AttendanceStatus.WEEKEND : AttendanceStatus.ABSENT);

            ZoneId empZone = timezoneService.resolveEffectiveZone(emp.getBranch(), tenant);
            recordRepository.save(AttendanceRecord.builder()
                    .tenant(tenant)
                    .employee(emp)
                    .branch(emp.getBranch())
                    .timezone(empZone.getId())
                    .shiftAssignment(assignment)
                    .shift(assignment != null ? assignment.getShift() : null)
                    .attendanceDate(targetDate)
                    .status(status)
                    .scheduledWorkMinutes(assignment != null ? assignment.getShift().getStandardWorkMinutes() : 480)
                    .calculatedAt(now)
                    .build());
        }

        log.info("Generated {} missing attendance records for {} in tenant {}",
                activeEmployees.size(), targetDate, tenantId);
    }

    public List<Tenant> getActiveTenants() {
        return tenantRepository.findAll().stream()
                .filter(t -> t.getStatus() == TenantStatus.ACTIVE && !Boolean.TRUE.equals(t.getIsDeleted()))
                .toList();
    }
}
