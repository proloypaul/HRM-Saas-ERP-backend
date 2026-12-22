package com.hrm.saas.domain.attendance.dto.request;

import com.hrm.saas.domain.attendance.enums.PunchSource;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckInRequest {
    private UUID employeeId;
    @Builder.Default
    private PunchSource source = PunchSource.WEB;
    private Double latitude;
    private Double longitude;
    private String notes;
    private String idempotencyKey;
}
