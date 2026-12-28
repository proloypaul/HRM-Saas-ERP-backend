package com.hrm.saas.domain.attendance.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewAdjustmentRequest {

    @NotNull(message = "Approval decision is required")
    private Boolean approve;

    private String reviewNotes;
}
