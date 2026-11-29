package com.hrm.saas.domain.subscription.service;

import com.hrm.saas.domain.subscription.dto.response.EntitlementSummaryResponse;

import java.util.UUID;

public interface EntitlementService {

    boolean isFeatureEnabled(UUID tenantId, String featureCode);

    Long getFeatureLimit(UUID tenantId, String featureCode);

    boolean canConsume(UUID tenantId, String featureCode, long increment);

    void validateFeatureAccess(UUID tenantId, String featureCode);

    void validateLimit(UUID tenantId, String featureCode, long increment);

    EntitlementSummaryResponse getTenantEntitlementSummary(UUID tenantId);
}
