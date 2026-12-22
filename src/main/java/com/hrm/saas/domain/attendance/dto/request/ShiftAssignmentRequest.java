package com.hrm.saas.domain.attendance.dto.request;

import com.hrm.saas.domain.attendance.enums.ShiftAssignmentType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftAssignmentRequest {

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotNull(message = "Shift ID is required")
    private UUID shiftId;

    private UUID workScheduleId;

    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    @Builder.Default
    private ShiftAssignmentType assignmentType = ShiftAssignmentType.PERMANENT;
}
