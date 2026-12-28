package com.hrm.saas.domain.attendance.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.attendance.dto.response.AttendanceRecordResponse;
import com.hrm.saas.domain.attendance.dto.response.DailyAttendanceSummaryResponse;
import com.hrm.saas.domain.attendance.dto.response.MonthlyEmployeeAttendanceReport;
import com.hrm.saas.domain.attendance.entity.AttendanceRecord;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import com.hrm.saas.domain.attendance.mapper.AttendanceMapper;
import com.hrm.saas.domain.attendance.mapper.AttendanceReportMapper;
import com.hrm.saas.domain.attendance.repository.AttendanceRecordRepository;
import com.hrm.saas.domain.attendance.service.AttendanceReportService;
import com.hrm.saas.domain.attendance.specification.AttendanceSpecification;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceReportServiceImpl implements AttendanceReportService {

    private final AttendanceRecordRepository recordRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceMapper mapper;
    private final AttendanceReportMapper reportMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceRecordResponse> listRecords(
            UUID tenantId, LocalDate dateFrom, LocalDate dateTo,
            UUID employeeId, UUID departmentId, UUID branchId,
            AttendanceStatus status, Pageable pageable) {
        return recordRepository.findAll(
                AttendanceSpecification.filterRecords(tenantId, dateFrom, dateTo, employeeId, departmentId, branchId, status),
                pageable
        ).map(r -> mapper.toResponse(r, List.of()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceRecordResponse> getMyAttendance(
            UUID tenantId, UUID actorUserId, LocalDate dateFrom, LocalDate dateTo) {
        Employee employee = employeeRepository.findByUserIdAndTenantIdAndIsDeletedFalse(actorUserId, tenantId)
                .orElseThrow(() -> new AppException("Employee profile not linked to current user", HttpStatus.NOT_FOUND));

        LocalDate from = dateFrom != null ? dateFrom : LocalDate.now().withDayOfMonth(1);
        LocalDate to = dateTo != null ? dateTo : LocalDate.now();

        return recordRepository
                .findAllByTenantIdAndEmployeeIdAndAttendanceDateBetweenAndIsDeletedFalseOrderByAttendanceDateAsc(
                        tenantId, employee.getId(), from, to)
                .stream()
                .map(r -> mapper.toResponse(r, List.of()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DailyAttendanceSummaryResponse getDailySummary(UUID tenantId, LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now();
        List<AttendanceRecord> records = recordRepository
                .findAllByTenantIdAndAttendanceDateAndIsDeletedFalse(tenantId, target);

        return reportMapper.toDailySummaryResponse(target, records);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyEmployeeAttendanceReport> getMonthlyReport(
            UUID tenantId, int year, int month, UUID departmentId, UUID branchId) {
        YearMonth ym = YearMonth.of(year, month);
        List<AttendanceRecord> records = recordRepository.findAll(
                AttendanceSpecification.filterRecords(
                        tenantId, ym.atDay(1), ym.atEndOfMonth(), null, departmentId, branchId, null));

        Map<UUID, List<AttendanceRecord>> byEmployee = records.stream()
                .collect(Collectors.groupingBy(r -> r.getEmployee().getId()));

        return byEmployee.values().stream()
                .map(empRecords -> reportMapper.toMonthlyReportResponse(
                        empRecords.get(0).getEmployee(), year, month, empRecords))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportMonthlyCsv(UUID tenantId, int year, int month, UUID departmentId, UUID branchId) {
        List<MonthlyEmployeeAttendanceReport> rows = getMonthlyReport(tenantId, year, month, departmentId, branchId);
        StringBuilder sb = new StringBuilder();
        sb.append("Employee Code,Employee Name,Department,Branch,Present,Late,Half Day,Absent,Leave,Holiday,Weekend,Worked Minutes,Overtime Minutes,Late Minutes\n");
        for (MonthlyEmployeeAttendanceReport r : rows) {
            sb.append(String.format("%s,\"%s\",\"%s\",\"%s\",%d,%d,%d,%d,%d,%d,%d,%d,%d,%d\n",
                    r.getEmployeeCode(),
                    r.getEmployeeName(),
                    r.getDepartmentName() != null ? r.getDepartmentName() : "",
                    r.getBranchName() != null ? r.getBranchName() : "",
                    r.getPresentDays(), r.getLateDays(), r.getHalfDays(), r.getAbsentDays(),
                    r.getLeaveDays(), r.getHolidayDays(), r.getWeekendDays(),
                    r.getTotalWorkedMinutes(), r.getTotalOvertimeMinutes(), r.getTotalLateMinutes()));
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}
