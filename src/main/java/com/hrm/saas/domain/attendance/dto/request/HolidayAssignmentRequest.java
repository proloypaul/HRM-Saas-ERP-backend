package com.hrm.saas.domain.attendance.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HolidayAssignmentRequest {

    @NotNull(message = "Holiday calendar ID is required")
    private UUID holidayCalendarId;

    private UUID branchId;

    private UUID departmentId;
}
