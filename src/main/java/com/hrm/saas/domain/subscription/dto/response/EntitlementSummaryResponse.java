package com.hrm.saas.domain.subscription.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntitlementSummaryResponse {
    private String planCode;
    private String planName;
    private String subscriptionStatus;
    private Map<String, Boolean> features;
    private Map<String, Long> limits;
    private Map<String, Long> usages;
}
