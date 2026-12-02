package com.hrm.saas.domain.subscription.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.subscription.dto.response.EntitlementSummaryResponse;
import com.hrm.saas.domain.subscription.entity.Plan;
import com.hrm.saas.domain.subscription.entity.PlanFeature;
import com.hrm.saas.domain.subscription.entity.Subscription;
import com.hrm.saas.domain.subscription.enums.FeatureType;
import com.hrm.saas.domain.subscription.enums.SubscriptionStatus;
import com.hrm.saas.domain.subscription.repository.SubscriptionRepository;
import com.hrm.saas.domain.subscription.service.EntitlementService;
import com.hrm.saas.domain.subscription.service.SubscriptionCacheService;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntitlementServiceImpl implements EntitlementService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionCacheService subscriptionCacheService;
    private final UsageTrackingService usageTrackingService;

    @Override
    @Transactional(readOnly = true)
    public boolean isFeatureEnabled(UUID tenantId, String featureCode) {
        if (tenantId == null || featureCode == null)
            return false;

        // 1. Check Redis Cache
        Map<String, Boolean> cached = subscriptionCacheService.getCachedFeatures(tenantId);
        if (cached != null) {
            return cached.getOrDefault(featureCode.toUpperCase(), false);
        }

        // 2. Cache miss: load from active subscription
        Map<String, Boolean> featureMap = resolveAndCacheFeatures(tenantId);
        return featureMap.getOrDefault(featureCode.toUpperCase(), false);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getFeatureLimit(UUID tenantId, String featureCode) {
        if (tenantId == null || featureCode == null)
            return 0L;

        Map<String, Long> cached = subscriptionCacheService.getCachedLimits(tenantId);
        if (cached != null) {
            return cached.getOrDefault(featureCode.toUpperCase(), -1L);
        }

        Map<String, Long> limitMap = resolveAndCacheLimits(tenantId);
        return limitMap.getOrDefault(featureCode.toUpperCase(), -1L);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canConsume(UUID tenantId, String featureCode, long increment) {
        Long limit = getFeatureLimit(tenantId, featureCode);
        if (limit == null || limit == -1) {
            return true; // Unlimited
        }

        long currentUsage = usageTrackingService.getCurrentUsage(tenantId, featureCode);
        return (currentUsage + increment) <= limit;
    }

    private Subscription getActiveOrTrialingSubscription(UUID tenantId) {
        List<Subscription> subs = subscriptionRepository.findActiveOrTrialingListByTenantId(tenantId);
        return subs.isEmpty() ? null : subs.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public void validateFeatureAccess(UUID tenantId, String featureCode) {
        // First check if suspended
        List<Subscription> suspended = subscriptionRepository.findSuspendedListByTenantId(tenantId);
        if (!suspended.isEmpty()) {
            throw new AppException(
                    "Workspace subscription is currently suspended. Please contact support or resolve billing.",
                    HttpStatus.PAYMENT_REQUIRED);
        }

        Subscription sub = getActiveOrTrialingSubscription(tenantId);
        if (sub == null) {
            throw new AppException("No active subscription plan found for this workspace. Please subscribe to proceed.",
                    HttpStatus.PAYMENT_REQUIRED);
        }

        if (!isFeatureEnabled(tenantId, featureCode)) {
            throw new AppException("Feature '" + featureCode + "' is not included in your current subscription plan ("
                    + sub.getPlan().getName() + "). Please upgrade your plan.", HttpStatus.FORBIDDEN);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void validateLimit(UUID tenantId, String featureCode, long increment) {
        Long limit = getFeatureLimit(tenantId, featureCode);
        if (limit != null && limit != -1) {
            long currentUsage = usageTrackingService.getCurrentUsage(tenantId, featureCode);
            if ((currentUsage + increment) > limit) {
                throw new AppException("Plan limit exceeded for " + featureCode + ". Current usage: " + currentUsage
                        + ", Limit: " + limit + ". Please upgrade your plan.", HttpStatus.CONFLICT);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public EntitlementSummaryResponse getTenantEntitlementSummary(UUID tenantId) {
        Subscription sub = getActiveOrTrialingSubscription(tenantId);

        if (sub == null) {
            return EntitlementSummaryResponse.builder()
                    .planCode("NONE")
                    .planName("No Active Plan")
                    .subscriptionStatus("NONE")
                    .features(Map.of())
                    .limits(Map.of())
                    .usages(Map.of())
                    .build();
        }

        Map<String, Boolean> features = resolveAndCacheFeatures(tenantId);
        Map<String, Long> limits = resolveAndCacheLimits(tenantId);

        Map<String, Long> usages = new HashMap<>();
        for (String fCode : limits.keySet()) {
            usages.put(fCode, usageTrackingService.getCurrentUsage(tenantId, fCode));
        }

        return EntitlementSummaryResponse.builder()
                .planCode(sub.getPlan().getCode())
                .planName(sub.getPlan().getName())
                .subscriptionStatus(sub.getStatus().name())
                .features(features)
                .limits(limits)
                .usages(usages)
                .build();
    }

    private Map<String, Boolean> resolveAndCacheFeatures(UUID tenantId) {
        Subscription sub = getActiveOrTrialingSubscription(tenantId);
        Map<String, Boolean> featureMap = new HashMap<>();

        if (sub != null && sub.isActiveOrTrialing()) {
            Plan plan = sub.getPlan();
            log.info("Resolving features for tenant {} with plan: {} (features count: {})",
                    tenantId, plan != null ? plan.getCode() : "null",
                    plan != null && plan.getFeatures() != null ? plan.getFeatures().size() : 0);
            if (plan != null && plan.getFeatures() != null) {
                for (PlanFeature pf : plan.getFeatures()) {
                    if (pf.getFeatureType() == FeatureType.BOOLEAN) {
                        featureMap.put(pf.getFeatureCode().toUpperCase(), Boolean.TRUE.equals(pf.getIsEnabled()));
                    }
                }
            }
        } else {
            log.warn("Subscription for tenant {} is null or not active/trialing: {}", tenantId, sub != null ? sub.getStatus() : "null");
        }

        subscriptionCacheService.cacheFeatures(tenantId, featureMap);
        return featureMap;
    }

private Map<String, Long> resolveAndCacheLimits(UUID tenantId) {
        Subscription sub = getActiveOrTrialingSubscription(tenantId);
        Map<String, Long> limitMap = new HashMap<>();

        if (sub != null && sub.isActiveOrTrialing()) {
            Plan plan = sub.getPlan();
            if (plan.getFeatures() != null) {
                for (PlanFeature pf : plan.getFeatures()) {
                    if (pf.getFeatureType() == FeatureType.NUMERIC_LIMIT) {
                        limitMap.put(pf.getFeatureCode().toUpperCase(), pf.getLimitValue() != null ? pf.getLimitValue() : -1L);
                    }
                }
            }
        }

        subscriptionCacheService.cacheLimits(tenantId, limitMap);
        return limitMap;
    }
}
