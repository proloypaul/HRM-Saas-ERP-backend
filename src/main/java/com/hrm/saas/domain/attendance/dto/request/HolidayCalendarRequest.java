package com.hrm.saas.domain.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HolidayCalendarRequest {

    @NotBlank(message = "Calendar code is required")
    private String code;

    @NotBlank(message = "Calendar name is required")
    private String name;

    private String description;

    @Builder.Default
    private Boolean isDefault = false;

    @Builder.Default
    private Boolean isActive = true;
}
