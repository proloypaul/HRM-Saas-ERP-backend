package com.hrm.saas.domain.subscription.service;

import com.hrm.saas.domain.subscription.dto.response.SubscriptionUsageResponse;

import java.util.List;
import java.util.UUID;

public interface UsageTrackingService {

    long getCurrentUsage(UUID tenantId, String featureCode);

    void recordUsage(UUID tenantId, String featureCode, long currentValue);

    void incrementUsage(UUID tenantId, String featureCode, long amount);

    void decrementUsage(UUID tenantId, String featureCode, long amount);

    List<SubscriptionUsageResponse> getTenantUsages(UUID tenantId);
}
