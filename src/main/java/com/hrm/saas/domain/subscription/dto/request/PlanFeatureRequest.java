package com.hrm.saas.domain.subscription.dto.request;

import com.hrm.saas.domain.subscription.enums.FeatureType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanFeatureRequest {

    @NotBlank(message = "Feature code is required")
    private String featureCode;

    @NotNull(message = "Feature type is required")
    private FeatureType featureType;

    @Builder.Default
    private Boolean isEnabled = true;

    private Long limitValue;

    @Builder.Default
    private Boolean isOverageAllowed = false;

    private String description;
}
