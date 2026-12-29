package com.hrm.saas.domain.attendance.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkScheduleRequest {

    private UUID branchId;

    @NotBlank(message = "Schedule code is required")
    private String code;

    @NotBlank(message = "Schedule name is required")
    private String name;

    private String description;

    @Builder.Default
    private Boolean isDefault = false;

    @Builder.Default
    private Boolean isActive = true;

    @Valid
    private List<WorkScheduleDayRequest> days;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkScheduleDayRequest {
        @NotNull
        private DayOfWeek dayOfWeek;
        @Builder.Default
        private Boolean isWorkingDay = true;
        private UUID shiftId;
        private LocalTime scheduledStartTime;
        private LocalTime scheduledEndTime;
        private Integer breakMinutes;
    }
}
