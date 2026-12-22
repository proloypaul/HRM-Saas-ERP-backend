package com.hrm.saas.domain.attendance.dto.response;

import com.hrm.saas.domain.attendance.enums.PunchSource;
import com.hrm.saas.domain.attendance.enums.SessionStatus;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSessionResponse {
    private UUID id;
    private Instant checkInTime;
    private Instant checkOutTime;
    private PunchSource checkInSource;
    private PunchSource checkOutSource;
    private Integer workedMinutes;
    private SessionStatus sessionStatus;
    private String notes;
}
