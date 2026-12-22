package com.hrm.saas.domain.attendance.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HolidayCalendarResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private Boolean isDefault;
    private Boolean isActive;
}
