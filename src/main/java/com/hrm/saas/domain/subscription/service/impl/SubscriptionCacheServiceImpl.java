package com.hrm.saas.domain.subscription.service.impl;

import com.hrm.saas.common.cache.RedisCacheService;
import com.hrm.saas.config.RedisCacheProperties;
import com.hrm.saas.domain.subscription.service.SubscriptionCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionCacheServiceImpl implements SubscriptionCacheService {

    private final RedisCacheService redisCacheService;
    private final RedisCacheProperties cacheProperties;

    private String buildFeaturesKey(UUID tenantId) {
        return "sub:features:" + tenantId;
    }

    private String buildLimitsKey(UUID tenantId) {
        return "sub:limits:" + tenantId;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Boolean> getCachedFeatures(UUID tenantId) {
        if (tenantId == null) return null;
        Optional<Map> cached = redisCacheService.get(buildFeaturesKey(tenantId), Map.class);
        return cached.orElse(null);
    }

    @Override
    public void cacheFeatures(UUID tenantId, Map<String, Boolean> features) {
        if (tenantId == null || features == null) return;
        redisCacheService.set(buildFeaturesKey(tenantId), features, cacheProperties.getDefaultTtl());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Long> getCachedLimits(UUID tenantId) {
        if (tenantId == null) return null;
        Optional<Map> cached = redisCacheService.get(buildLimitsKey(tenantId), Map.class);
        return cached.orElse(null);
    }

    @Override
    public void cacheLimits(UUID tenantId, Map<String, Long> limits) {
        if (tenantId == null || limits == null) return;
        redisCacheService.set(buildLimitsKey(tenantId), limits, cacheProperties.getDefaultTtl());
    }

    @Override
    public void evictTenantSubscriptionCache(UUID tenantId) {
        if (tenantId == null) return;
        redisCacheService.evict(buildFeaturesKey(tenantId));
        redisCacheService.evict(buildLimitsKey(tenantId));
        log.debug("Evicted subscription entitlement cache for tenant: {}", tenantId);
    }
}
