package com.hrm.saas.domain.subscription.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionUsageResponse {
    private UUID id;
    private UUID subscriptionId;
    private UUID tenantId;
    private String featureCode;
    private Long currentValue;
    private Long allocatedLimit;
    private Double percentageUsed;
    private Instant periodStart;
    private Instant periodEnd;
    private Instant lastRecordedAt;
}
