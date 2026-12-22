package com.hrm.saas.domain.attendance.dto.response;

import com.hrm.saas.domain.attendance.enums.ShiftAssignmentType;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftAssignmentResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String employeeCode;
    private UUID shiftId;
    private String shiftName;
    private UUID workScheduleId;
    private String workScheduleName;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private ShiftAssignmentType assignmentType;
    private Boolean isActive;
}
