package com.hrm.saas.domain.subscription.service.impl;

import com.hrm.saas.domain.subscription.dto.response.SubscriptionUsageResponse;
import com.hrm.saas.domain.subscription.entity.Subscription;
import com.hrm.saas.domain.subscription.entity.SubscriptionUsage;
import com.hrm.saas.domain.subscription.mapper.SubscriptionMapper;
import com.hrm.saas.domain.subscription.repository.SubscriptionRepository;
import com.hrm.saas.domain.subscription.repository.SubscriptionUsageRepository;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsageTrackingServiceImpl implements UsageTrackingService {

    private final SubscriptionUsageRepository usageRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Override
    @Transactional(readOnly = true)
    public long getCurrentUsage(UUID tenantId, String featureCode) {
        if (tenantId == null || featureCode == null) return 0L;

        return usageRepository.findFirstByTenantIdAndFeatureCodeOrderByPeriodEndDesc(
                tenantId,
                featureCode.toUpperCase()
        ).map(SubscriptionUsage::getCurrentValue).orElse(0L);
    }

    @Override
    @Transactional
    public void recordUsage(UUID tenantId, String featureCode, long currentValue) {
        Subscription sub = subscriptionRepository.findActiveOrTrialingByTenantId(tenantId).orElse(null);
        if (sub == null) return;

        String code = featureCode.toUpperCase();
        SubscriptionUsage usage = usageRepository.findBySubscriptionIdAndFeatureCodeAndPeriodStart(
                sub.getId(),
                code,
                sub.getCurrentPeriodStart()
        ).orElseGet(() -> SubscriptionUsage.builder()
                .subscription(sub)
                .tenant(sub.getTenant())
                .featureCode(code)
                .currentValue(0L)
                .allocatedLimit(0L)
                .periodStart(sub.getCurrentPeriodStart())
                .periodEnd(sub.getCurrentPeriodEnd())
                .build());

        usage.setCurrentValue(currentValue);
        usage.setLastRecordedAt(Instant.now());
        usageRepository.save(usage);
        log.debug("Recorded usage for tenant {} - feature {}: {}", tenantId, code, currentValue);
    }

    @Override
    @Transactional
    public void incrementUsage(UUID tenantId, String featureCode, long amount) {
        long current = getCurrentUsage(tenantId, featureCode);
        recordUsage(tenantId, featureCode, Math.max(0, current + amount));
    }

    @Override
    @Transactional
    public void decrementUsage(UUID tenantId, String featureCode, long amount) {
        long current = getCurrentUsage(tenantId, featureCode);
        recordUsage(tenantId, featureCode, Math.max(0, current - amount));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionUsageResponse> getTenantUsages(UUID tenantId) {
        return usageRepository.findByTenantId(tenantId).stream()
                .map(subscriptionMapper::toUsageResponse)
                .toList();
    }
}
