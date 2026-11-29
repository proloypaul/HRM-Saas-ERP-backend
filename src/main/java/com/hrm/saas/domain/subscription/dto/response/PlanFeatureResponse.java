package com.hrm.saas.domain.subscription.dto.response;

import com.hrm.saas.domain.subscription.enums.FeatureType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanFeatureResponse {
    private UUID id;
    private String featureCode;
    private FeatureType featureType;
    private Boolean isEnabled;
    private Long limitValue;
    private Boolean isOverageAllowed;
    private String description;
}
