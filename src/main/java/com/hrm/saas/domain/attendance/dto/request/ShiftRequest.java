package com.hrm.saas.domain.attendance.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftRequest {

    private UUID branchId;

    @NotBlank(message = "Shift code is required")
    private String code;

    @NotBlank(message = "Shift name is required")
    private String name;

    private String description;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @Min(0)
    @Builder.Default
    private Integer breakMinutes = 60;

    @Min(0)
    @Builder.Default
    private Integer graceInMinutes = 15;

    @Min(0)
    @Builder.Default
    private Integer graceOutMinutes = 0;

    @Min(1)
    @Builder.Default
    private Integer standardWorkMinutes = 480;

    @Builder.Default
    private Boolean isActive = true;
}
