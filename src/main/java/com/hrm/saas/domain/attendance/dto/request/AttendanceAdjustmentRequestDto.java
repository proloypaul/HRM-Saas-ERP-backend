package com.hrm.saas.domain.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceAdjustmentRequestDto {

    private UUID employeeId;

    @NotNull(message = "Attendance date is required")
    private LocalDate attendanceDate;

    private Instant requestedCheckIn;

    private Instant requestedCheckOut;

    @NotBlank(message = "Reason is required")
    private String reason;
}
