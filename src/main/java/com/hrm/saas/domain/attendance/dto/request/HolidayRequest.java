package com.hrm.saas.domain.attendance.dto.request;

import com.hrm.saas.domain.attendance.enums.HolidayType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HolidayRequest {

    @NotNull(message = "Holiday calendar ID is required")
    private UUID holidayCalendarId;

    @NotBlank(message = "Holiday name is required")
    private String name;

    @NotNull(message = "Holiday date is required")
    private LocalDate holidayDate;

    @Builder.Default
    private HolidayType holidayType = HolidayType.PUBLIC;

    @Builder.Default
    private Boolean isRecurring = false;

    private String description;

    @Builder.Default
    private Boolean isActive = true;
}
