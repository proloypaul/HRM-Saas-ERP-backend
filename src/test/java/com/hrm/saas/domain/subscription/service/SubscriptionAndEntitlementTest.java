package com.hrm.saas.domain.subscription.service;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.subscription.constant.FeatureCodes;
import com.hrm.saas.domain.subscription.constant.PlanCodes;
import com.hrm.saas.domain.subscription.dto.request.AssignPlanRequest;
import com.hrm.saas.domain.subscription.dto.response.EntitlementSummaryResponse;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionResponse;
import com.hrm.saas.domain.subscription.entity.Plan;
import com.hrm.saas.domain.subscription.entity.PlanFeature;
import com.hrm.saas.domain.subscription.entity.Subscription;
import com.hrm.saas.domain.subscription.enums.BillingCycle;
import com.hrm.saas.domain.subscription.enums.FeatureType;
import com.hrm.saas.domain.subscription.enums.SubscriptionStatus;
import com.hrm.saas.domain.subscription.mapper.SubscriptionMapper;
import com.hrm.saas.domain.subscription.repository.PlanRepository;
import com.hrm.saas.domain.subscription.repository.SubscriptionInvoiceRepository;
import com.hrm.saas.domain.subscription.repository.SubscriptionRepository;
import com.hrm.saas.domain.subscription.service.impl.EntitlementServiceImpl;
import com.hrm.saas.domain.subscription.service.impl.SubscriptionServiceImpl;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionAndEntitlementTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private PlanRepository planRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private SubscriptionInvoiceRepository invoiceRepository;

    @Mock
    private SubscriptionCacheService subscriptionCacheService;

    @Mock
    private UsageTrackingService usageTrackingService;

    @Spy
    private SubscriptionMapper subscriptionMapper = new SubscriptionMapper();

    @InjectMocks
    private SubscriptionServiceImpl subscriptionService;

    private EntitlementServiceImpl entitlementService;

    private Tenant sampleTenant;
    private Plan freePlan;
    private Plan starterPlan;
    private Subscription activeStarterSubscription;

    @BeforeEach
    void setUp() {
        entitlementService = new EntitlementServiceImpl(
                subscriptionRepository,
                subscriptionCacheService,
                usageTrackingService
        );

        // Mockito returns empty Map (not null) by default for Map return types.
        // We need null to trigger the cache-miss path and resolve features from DB.
        lenient().when(subscriptionCacheService.getCachedFeatures(any())).thenReturn(null);
        lenient().when(subscriptionCacheService.getCachedLimits(any())).thenReturn(null);

        sampleTenant = Tenant.builder()
                .id(UUID.randomUUID())
                .name("Acme Corp")
                .slug("acme")
                .build();

        freePlan = Plan.builder()
                .id(UUID.randomUUID())
                .code(PlanCodes.FREE)
                .name("Free Tier")
                .priceMonthly(BigDecimal.ZERO)
                .priceYearly(BigDecimal.ZERO)
                .features(new java.util.ArrayList<>(List.of(
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MODULE_PAYROLL)
                                .featureType(FeatureType.BOOLEAN)
                                .isEnabled(false)
                                .build(),
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MAX_EMPLOYEES)
                                .featureType(FeatureType.NUMERIC_LIMIT)
                                .limitValue(10L)
                                .build()
                )))
                .isActive(true)
                .build();

        starterPlan = Plan.builder()
                .id(UUID.randomUUID())
                .code(PlanCodes.STARTER)
                .name("Starter")
                .priceMonthly(BigDecimal.valueOf(1500))
                .priceYearly(BigDecimal.valueOf(15000))
                .features(new java.util.ArrayList<>(List.of(
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MODULE_PAYROLL)
                                .featureType(FeatureType.BOOLEAN)
                                .isEnabled(true)
                                .build(),
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MAX_EMPLOYEES)
                                .featureType(FeatureType.NUMERIC_LIMIT)
                                .limitValue(30L)
                                .build()
                )))
                .isActive(true)
                .build();

        activeStarterSubscription = Subscription.builder()
                .id(UUID.randomUUID())
                .tenant(sampleTenant)
                .plan(starterPlan)
                .status(SubscriptionStatus.ACTIVE)
                .billingCycle(BillingCycle.MONTHLY)
                .currentPeriodStart(Instant.now())
                .currentPeriodEnd(Instant.now().plusSeconds(86400 * 30))
                .build();
    }

    @Nested
    @DisplayName("Subscription Lifecycle Tests")
    class SubscriptionLifecycleTests {

        @Test
        @DisplayName("Should assign plan and initialize subscription")
        void shouldAssignPlanToTenant() {
            AssignPlanRequest request = AssignPlanRequest.builder()
                    .planId(starterPlan.getId())
                    .billingCycle(BillingCycle.MONTHLY)
                    .startTrial(false)
                    .build();

            when(tenantRepository.findById(sampleTenant.getId())).thenReturn(Optional.of(sampleTenant));
            when(planRepository.findByIdWithFeatures(starterPlan.getId())).thenReturn(Optional.of(starterPlan));
            when(subscriptionRepository.findActiveOrTrialingListByTenantId(sampleTenant.getId())).thenReturn(List.of());
            when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(inv -> inv.getArgument(0));

            SubscriptionResponse response = subscriptionService.assignPlanToTenant(sampleTenant.getId(), request);

            assertNotNull(response);
            assertEquals(starterPlan.getCode(), response.getPlan().getCode());
            assertEquals(SubscriptionStatus.ACTIVE, response.getStatus());
            verify(subscriptionCacheService).evictTenantSubscriptionCache(sampleTenant.getId());
        }

        @Test
        @DisplayName("Should suspend subscription and evict cache")
        void shouldSuspendSubscription() {
            when(subscriptionRepository.findActiveOrTrialingListByTenantId(sampleTenant.getId()))
                    .thenReturn(List.of(activeStarterSubscription));
            when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(inv -> inv.getArgument(0));

            SubscriptionResponse response = subscriptionService.suspendSubscription(sampleTenant.getId(), "Payment overdue");

            assertNotNull(response);
            assertEquals(SubscriptionStatus.SUSPENDED, response.getStatus());
            assertEquals("Payment overdue", response.getCancellationReason());
            verify(subscriptionCacheService).evictTenantSubscriptionCache(sampleTenant.getId());
        }
    }

    @Nested
    @DisplayName("Feature Entitlement & Isolation Tests")
    class EntitlementTests {

        @Test
        @DisplayName("Tenant with STARTER plan has MODULE_PAYROLL enabled")
        void shouldAllowPayrollForStarterPlan() {
            when(subscriptionRepository.findActiveOrTrialingListByTenantId(sampleTenant.getId()))
                    .thenReturn(List.of(activeStarterSubscription));

            boolean hasPayroll = entitlementService.isFeatureEnabled(sampleTenant.getId(), FeatureCodes.MODULE_PAYROLL);
            assertTrue(hasPayroll, "Starter plan must have Payroll enabled");
            assertDoesNotThrow(() -> entitlementService.validateFeatureAccess(sampleTenant.getId(), FeatureCodes.MODULE_PAYROLL));
        }

        @Test
        @DisplayName("Tenant with FREE plan does NOT have MODULE_PAYROLL and throws 403 Forbidden")
        void shouldRejectPayrollForFreePlan() {
            Subscription freeSub = Subscription.builder()
                    .id(UUID.randomUUID())
                    .tenant(sampleTenant)
                    .plan(freePlan)
                    .status(SubscriptionStatus.ACTIVE)
                    .build();

            when(subscriptionRepository.findActiveOrTrialingListByTenantId(sampleTenant.getId()))
                    .thenReturn(List.of(freeSub));

            boolean hasPayroll = entitlementService.isFeatureEnabled(sampleTenant.getId(), FeatureCodes.MODULE_PAYROLL);
            assertFalse(hasPayroll, "Free plan must not have Payroll enabled");

            AppException ex = assertThrows(AppException.class, () ->
                    entitlementService.validateFeatureAccess(sampleTenant.getId(), FeatureCodes.MODULE_PAYROLL));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
            assertTrue(ex.getMessage().contains("not included in your current subscription plan"));
        }

        @Test
        @DisplayName("Suspended subscription throws 402 PAYMENT_REQUIRED")
        void shouldRejectAccessWhenSuspended() {
            activeStarterSubscription.setStatus(SubscriptionStatus.SUSPENDED);
            when(subscriptionRepository.findSuspendedListByTenantId(sampleTenant.getId()))
                    .thenReturn(List.of(activeStarterSubscription));

            AppException ex = assertThrows(AppException.class, () ->
                    entitlementService.validateFeatureAccess(sampleTenant.getId(), FeatureCodes.MODULE_PAYROLL));

            assertEquals(HttpStatus.PAYMENT_REQUIRED, ex.getStatus());
            assertTrue(ex.getMessage().contains("suspended"));
        }

        @Test
        @DisplayName("Enforce employee limit boundary: allow under limit, reject over limit")
        void shouldEnforceEmployeeLimit() {
            when(subscriptionRepository.findActiveOrTrialingListByTenantId(sampleTenant.getId()))
                    .thenReturn(List.of(activeStarterSubscription));

            // Current usage is 29 out of 30
            when(usageTrackingService.getCurrentUsage(sampleTenant.getId(), FeatureCodes.MAX_EMPLOYEES)).thenReturn(29L);

            // Can add 1 employee (29 + 1 = 30 <= 30) -> Allowed
            assertTrue(entitlementService.canConsume(sampleTenant.getId(), FeatureCodes.MAX_EMPLOYEES, 1L));
            assertDoesNotThrow(() -> entitlementService.validateLimit(sampleTenant.getId(), FeatureCodes.MAX_EMPLOYEES, 1L));

            // Trying to add 2 employees (29 + 2 = 31 > 30) -> Rejected
            assertFalse(entitlementService.canConsume(sampleTenant.getId(), FeatureCodes.MAX_EMPLOYEES, 2L));
            AppException ex = assertThrows(AppException.class, () ->
                    entitlementService.validateLimit(sampleTenant.getId(), FeatureCodes.MAX_EMPLOYEES, 2L));

            assertEquals(HttpStatus.CONFLICT, ex.getStatus());
            assertTrue(ex.getMessage().contains("Plan limit exceeded"));
        }
    }
}
