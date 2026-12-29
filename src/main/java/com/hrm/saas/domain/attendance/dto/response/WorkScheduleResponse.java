package com.hrm.saas.domain.attendance.dto.response;

import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkScheduleResponse {
    private UUID id;
    private UUID branchId;
    private String branchName;
    private String code;
    private String name;
    private String description;
    private Boolean isDefault;
    private Boolean isActive;
    private List<WorkScheduleDayResponse> days;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkScheduleDayResponse {
        private UUID id;
        private DayOfWeek dayOfWeek;
        private Boolean isWorkingDay;
        private UUID shiftId;
        private String shiftName;
        private LocalTime scheduledStartTime;
        private LocalTime scheduledEndTime;
        private Integer breakMinutes;
    }
}
