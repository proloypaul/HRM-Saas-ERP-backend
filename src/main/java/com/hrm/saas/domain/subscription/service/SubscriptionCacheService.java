package com.hrm.saas.domain.subscription.service;

import java.util.Map;
import java.util.UUID;

public interface SubscriptionCacheService {

    Map<String, Boolean> getCachedFeatures(UUID tenantId);

    void cacheFeatures(UUID tenantId, Map<String, Boolean> features);

    Map<String, Long> getCachedLimits(UUID tenantId);

    void cacheLimits(UUID tenantId, Map<String, Long> limits);

    void evictTenantSubscriptionCache(UUID tenantId);
}
