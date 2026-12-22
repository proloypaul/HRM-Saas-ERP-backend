package com.hrm.saas.domain.attendance.dto.response;

import com.hrm.saas.domain.attendance.enums.HolidayType;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HolidayResponse {
    private UUID id;
    private UUID holidayCalendarId;
    private String name;
    private LocalDate holidayDate;
    private HolidayType holidayType;
    private Boolean isRecurring;
    private String description;
    private Boolean isActive;
}
