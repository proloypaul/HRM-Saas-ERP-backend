package com.hrm.saas.domain.subscription.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.subscription.constant.PlanCodes;
import com.hrm.saas.domain.subscription.dto.request.AssignPlanRequest;
import com.hrm.saas.domain.subscription.dto.request.CancelSubscriptionRequest;
import com.hrm.saas.domain.subscription.dto.request.ChangeSubscriptionPlanRequest;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionInvoiceResponse;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionResponse;
import com.hrm.saas.domain.subscription.entity.Plan;
import com.hrm.saas.domain.subscription.entity.Subscription;
import com.hrm.saas.domain.subscription.enums.BillingCycle;
import com.hrm.saas.domain.subscription.enums.SubscriptionStatus;
import com.hrm.saas.domain.subscription.mapper.SubscriptionMapper;
import com.hrm.saas.domain.subscription.repository.PlanRepository;
import com.hrm.saas.domain.subscription.repository.SubscriptionInvoiceRepository;
import com.hrm.saas.domain.subscription.repository.SubscriptionRepository;
import com.hrm.saas.domain.subscription.service.SubscriptionCacheService;
import com.hrm.saas.domain.subscription.service.SubscriptionService;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final TenantRepository tenantRepository;
    private final SubscriptionInvoiceRepository invoiceRepository;
    private final SubscriptionCacheService subscriptionCacheService;
    private final SubscriptionMapper subscriptionMapper;

    private Subscription getActiveOrTrialingSubscription(UUID tenantId) {
        List<Subscription> subs = subscriptionRepository.findActiveOrTrialingListByTenantId(tenantId);
        return subs.isEmpty() ? null : subs.get(0);
    }

    @Override
    @Transactional
    public SubscriptionResponse assignPlanToTenant(UUID tenantId, AssignPlanRequest request) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new AppException("Tenant not found with ID: " + tenantId, HttpStatus.NOT_FOUND));

        Plan plan = planRepository.findByIdWithFeatures(request.getPlanId())
                .orElseThrow(() -> new AppException("Plan not found with ID: " + request.getPlanId(), HttpStatus.NOT_FOUND));

        // Close any existing active/trialing subscriptions
        Subscription existing = getActiveOrTrialingSubscription(tenantId);
        if (existing != null) {
            existing.setStatus(SubscriptionStatus.CANCELED);
            existing.setCanceledAt(Instant.now());
            existing.setCancellationReason("Replaced by new plan assignment: " + plan.getCode());
            subscriptionRepository.save(existing);
        }

        Instant now = Instant.now();
        boolean isTrial = Boolean.TRUE.equals(request.getStartTrial()) && plan.getTrialDays() > 0;
        Instant periodEnd = isTrial
                ? now.plus(Duration.ofDays(plan.getTrialDays()))
                : (request.getBillingCycle() == BillingCycle.YEARLY ? now.plus(Duration.ofDays(365)) : now.plus(Duration.ofDays(30)));

        Subscription subscription = Subscription.builder()
                .tenant(tenant)
                .plan(plan)
                .status(isTrial ? SubscriptionStatus.TRIALING : SubscriptionStatus.ACTIVE)
                .billingCycle(request.getBillingCycle() != null ? request.getBillingCycle() : BillingCycle.MONTHLY)
                .startsAt(now)
                .currentPeriodStart(now)
                .currentPeriodEnd(periodEnd)
                .trialEndsAt(isTrial ? periodEnd : null)
                .build();

        Subscription saved = subscriptionRepository.save(subscription);
        subscriptionCacheService.evictTenantSubscriptionCache(tenantId);
        log.info("Assigned plan '{}' to tenant '{}' with status {}", plan.getCode(), tenant.getSlug(), saved.getStatus());
        return subscriptionMapper.toSubscriptionResponse(saved);
    }

    @Override
    @Transactional
    public SubscriptionResponse initializeDefaultSubscriptionForTenant(Tenant tenant) {
        Plan freePlan = planRepository.findByCodeWithFeatures(PlanCodes.FREE)
                .orElseGet(() -> planRepository.findAllActiveWithFeatures().stream().findFirst()
                        .orElseThrow(() -> new AppException("No subscription plan available to seed tenant")));

        Instant now = Instant.now();
        Instant periodEnd = now.plus(Duration.ofDays(365 * 10)); // Indefinite free tier

        Subscription subscription = Subscription.builder()
                .tenant(tenant)
                .plan(freePlan)
                .status(SubscriptionStatus.ACTIVE)
                .billingCycle(BillingCycle.MONTHLY)
                .startsAt(now)
                .currentPeriodStart(now)
                .currentPeriodEnd(periodEnd)
                .build();

        Subscription saved = subscriptionRepository.save(subscription);
        subscriptionCacheService.evictTenantSubscriptionCache(tenant.getId());
        log.info("Initialized default '{}' subscription for newly registered tenant '{}'", freePlan.getCode(), tenant.getSlug());
        return subscriptionMapper.toSubscriptionResponse(saved);
    }

    @Override
    @Transactional
    public SubscriptionResponse changePlan(UUID tenantId, ChangeSubscriptionPlanRequest request) {
        Subscription activeSub = Optional.ofNullable(getActiveOrTrialingSubscription(tenantId))
                .orElseThrow(() -> new AppException("No active subscription found for tenant", HttpStatus.NOT_FOUND));

        Plan newPlan = planRepository.findByIdWithFeatures(request.getNewPlanId())
                .orElseThrow(() -> new AppException("Target plan not found with ID: " + request.getNewPlanId(), HttpStatus.NOT_FOUND));

        if (Boolean.TRUE.equals(request.getImmediate())) {
            activeSub.setPlan(newPlan);
            activeSub.setBillingCycle(request.getBillingCycle());
            activeSub.setNextPlan(null);
            activeSub.setCancelAtPeriodEnd(false);

            Instant now = Instant.now();
            activeSub.setCurrentPeriodStart(now);
            activeSub.setCurrentPeriodEnd(request.getBillingCycle() == BillingCycle.YEARLY
                    ? now.plus(Duration.ofDays(365))
                    : now.plus(Duration.ofDays(30)));

            Subscription updated = subscriptionRepository.save(activeSub);
            subscriptionCacheService.evictTenantSubscriptionCache(tenantId);
            log.info("Immediately changed subscription plan for tenant {} to '{}'", tenantId, newPlan.getCode());
            return subscriptionMapper.toSubscriptionResponse(updated);
        } else {
            activeSub.setNextPlan(newPlan);
            Subscription scheduled = subscriptionRepository.save(activeSub);
            log.info("Scheduled plan change for tenant {} to '{}' at period end ({})",
                    tenantId, newPlan.getCode(), activeSub.getCurrentPeriodEnd());
            return subscriptionMapper.toSubscriptionResponse(scheduled);
        }
    }

    @Override
    @Transactional
    public SubscriptionResponse activateSubscription(UUID tenantId) {
        Subscription activeSub = Optional.ofNullable(getActiveOrTrialingSubscription(tenantId))
                .orElseThrow(() -> new AppException("No active or trialing subscription found for tenant", HttpStatus.NOT_FOUND));

        activeSub.setStatus(SubscriptionStatus.ACTIVE);
        activeSub.setSuspendedAt(null);
        Subscription updated = subscriptionRepository.save(activeSub);
        subscriptionCacheService.evictTenantSubscriptionCache(tenantId);
        log.info("Activated subscription for tenant {}", tenantId);
        return subscriptionMapper.toSubscriptionResponse(updated);
    }

    @Override
    @Transactional
    public SubscriptionResponse suspendSubscription(UUID tenantId, String reason) {
        Subscription activeSub = Optional.ofNullable(getActiveOrTrialingSubscription(tenantId))
                .orElseThrow(() -> new AppException("No subscription found to suspend", HttpStatus.NOT_FOUND));

        activeSub.setStatus(SubscriptionStatus.SUSPENDED);
        activeSub.setSuspendedAt(Instant.now());
        activeSub.setCancellationReason(reason);
        Subscription updated = subscriptionRepository.save(activeSub);
        subscriptionCacheService.evictTenantSubscriptionCache(tenantId);
        log.warn("Suspended subscription for tenant {} - Reason: {}", tenantId, reason);
        return subscriptionMapper.toSubscriptionResponse(updated);
    }

    @Override
    @Transactional
    public SubscriptionResponse cancelSubscription(UUID tenantId, CancelSubscriptionRequest request) {
        Subscription activeSub = Optional.ofNullable(getActiveOrTrialingSubscription(tenantId))
                .orElseThrow(() -> new AppException("No active subscription to cancel", HttpStatus.NOT_FOUND));

        if (Boolean.TRUE.equals(request.getCancelAtPeriodEnd())) {
            activeSub.setCancelAtPeriodEnd(true);
            activeSub.setCancellationReason(request.getReason());
        } else {
            activeSub.setStatus(SubscriptionStatus.CANCELED);
            activeSub.setCanceledAt(Instant.now());
            activeSub.setCancellationReason(request.getReason());
            subscriptionCacheService.evictTenantSubscriptionCache(tenantId);
        }

        Subscription updated = subscriptionRepository.save(activeSub);
        log.info("Canceled subscription for tenant {} (cancelAtPeriodEnd={})", tenantId, request.getCancelAtPeriodEnd());
        return subscriptionMapper.toSubscriptionResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponse getActiveSubscription(UUID tenantId) {
        Subscription sub = Optional.ofNullable(getActiveOrTrialingSubscription(tenantId))
                .orElseThrow(() -> new AppException("No active subscription found for workspace", HttpStatus.NOT_FOUND));
        return subscriptionMapper.toSubscriptionResponse(sub);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getTenantSubscriptionHistory(UUID tenantId) {
        return subscriptionRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(subscriptionMapper::toSubscriptionResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionInvoiceResponse> getTenantInvoices(UUID tenantId) {
        return invoiceRepository.findByTenantIdOrderByDueDateDesc(tenantId).stream()
                .map(subscriptionMapper::toInvoiceResponse)
                .toList();
    }
}
