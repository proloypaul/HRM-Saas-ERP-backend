package com.hrm.saas.domain.attendance.dto.response;

import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecordResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeCode;
    private String employeeName;
    private LocalDate attendanceDate;
    private UUID shiftId;
    private String shiftName;
    private UUID branchId;
    private String branchName;
    private String timezone;
    private AttendanceStatus status;
    private Integer scheduledWorkMinutes;
    private Integer workedMinutes;
    private Integer breakMinutes;
    private Integer lateMinutes;
    private Integer earlyDepartureMinutes;
    private Integer overtimeMinutes;
    private Instant checkInTime;
    private Instant checkOutTime;
    private Boolean isMissingCheckout;
    private Boolean isAdjusted;
    private List<AttendanceSessionResponse> sessions;
}
