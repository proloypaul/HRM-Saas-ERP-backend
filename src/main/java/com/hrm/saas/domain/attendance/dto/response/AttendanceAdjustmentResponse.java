package com.hrm.saas.domain.attendance.dto.response;

import com.hrm.saas.domain.attendance.enums.AdjustmentStatus;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceAdjustmentResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeCode;
    private String employeeName;
    private UUID attendanceRecordId;
    private LocalDate attendanceDate;
    private Instant requestedCheckIn;
    private Instant requestedCheckOut;
    private String reason;
    private AdjustmentStatus status;
    private UUID reviewedByUserId;
    private Instant reviewedAt;
    private String reviewNotes;
    private Instant createdAt;
}
