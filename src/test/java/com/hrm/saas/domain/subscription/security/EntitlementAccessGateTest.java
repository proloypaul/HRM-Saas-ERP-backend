package com.hrm.saas.domain.subscription.security;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.subscription.constant.FeatureCodes;
import com.hrm.saas.domain.subscription.constant.PlanCodes;
import com.hrm.saas.domain.subscription.entity.Plan;
import com.hrm.saas.domain.subscription.entity.PlanFeature;
import com.hrm.saas.domain.subscription.entity.Subscription;
import com.hrm.saas.domain.subscription.enums.BillingCycle;
import com.hrm.saas.domain.subscription.enums.FeatureType;
import com.hrm.saas.domain.subscription.enums.SubscriptionStatus;
import com.hrm.saas.domain.subscription.repository.SubscriptionRepository;
import com.hrm.saas.domain.subscription.service.SubscriptionCacheService;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import com.hrm.saas.domain.subscription.service.impl.EntitlementServiceImpl;
import com.hrm.saas.domain.tenant.entity.Tenant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Step 5.4 - Comprehensive Entitlement & Isolation Test Suite
 *
 * Verifies the Step 5.4 Acceptance & Completion Gate criteria:
 * 1. Tenant A (Starter/Pro) has Payroll entitlement and can access it.
 * 2. Tenant B (Free) does NOT have Payroll entitlement.
 * 3. Tenant B is rejected when calling Payroll APIs / evaluating feature entitlement (403 Forbidden).
 * 4. Employee limit is strictly enforced based on plan tier.
 * 5. Suspended subscriptions reject feature access (402 Payment Required).
 * 6. Entitlement security evaluator integrates seamlessly with SecurityContextHolder.
 * 7. Subscription entitlement works independently from user RBAC permissions.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Phase 05 - Step 5.4 Entitlement & SaaS Access Gate Tests")
class EntitlementAccessGateTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private SubscriptionCacheService subscriptionCacheService;

    @Mock
    private UsageTrackingService usageTrackingService;

    private EntitlementServiceImpl entitlementService;
    private EntitlementSecurityEvaluator securityEvaluator;

    private Tenant tenantA; // Company Alpha (Has Payroll - Starter Plan)
    private Tenant tenantB; // Company Beta (No Payroll - Free Plan)
    private Tenant tenantC; // Company Gamma (Suspended Plan)

    private Plan starterPlan;
    private Plan freePlan;

    private Subscription subTenantA;
    private Subscription subTenantB;
    private Subscription subTenantC;

    @BeforeEach
    void setUp() {
        entitlementService = new EntitlementServiceImpl(
                subscriptionRepository,
                subscriptionCacheService,
                usageTrackingService
        );
        securityEvaluator = new EntitlementSecurityEvaluator(entitlementService);

        // Bypassing Redis cache to verify business logic against repository
        lenient().when(subscriptionCacheService.getCachedFeatures(any())).thenReturn(null);
        lenient().when(subscriptionCacheService.getCachedLimits(any())).thenReturn(null);

        // Tenants
        tenantA = Tenant.builder().id(UUID.randomUUID()).name("Tenant A Corp").slug("tenant-a").build();
        tenantB = Tenant.builder().id(UUID.randomUUID()).name("Tenant B Ltd").slug("tenant-b").build();
        tenantC = Tenant.builder().id(UUID.randomUUID()).name("Tenant C Inc").slug("tenant-c").build();

        // Plans
        starterPlan = Plan.builder()
                .id(UUID.randomUUID())
                .code(PlanCodes.STARTER)
                .name("Starter Plan")
                .priceMonthly(BigDecimal.valueOf(49))
                .priceYearly(BigDecimal.valueOf(490))
                .features(new ArrayList<>(List.of(
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MODULE_PAYROLL)
                                .featureType(FeatureType.BOOLEAN)
                                .isEnabled(true)
                                .build(),
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MAX_EMPLOYEES)
                                .featureType(FeatureType.NUMERIC_LIMIT)
                                .limitValue(25L)
                                .build()
                )))
                .isActive(true)
                .build();

        freePlan = Plan.builder()
                .id(UUID.randomUUID())
                .code(PlanCodes.FREE)
                .name("Free Tier")
                .priceMonthly(BigDecimal.ZERO)
                .priceYearly(BigDecimal.ZERO)
                .features(new ArrayList<>(List.of(
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MODULE_PAYROLL)
                                .featureType(FeatureType.BOOLEAN)
                                .isEnabled(false)
                                .build(),
                        PlanFeature.builder()
                                .featureCode(FeatureCodes.MAX_EMPLOYEES)
                                .featureType(FeatureType.NUMERIC_LIMIT)
                                .limitValue(5L)
                                .build()
                )))
                .isActive(true)
                .build();

        // Subscriptions
        subTenantA = Subscription.builder()
                .id(UUID.randomUUID())
                .tenant(tenantA)
                .plan(starterPlan)
                .status(SubscriptionStatus.ACTIVE)
                .billingCycle(BillingCycle.MONTHLY)
                .currentPeriodStart(Instant.now())
                .currentPeriodEnd(Instant.now().plusSeconds(86400 * 30))
                .build();

        subTenantB = Subscription.builder()
                .id(UUID.randomUUID())
                .tenant(tenantB)
                .plan(freePlan)
                .status(SubscriptionStatus.ACTIVE)
                .billingCycle(BillingCycle.MONTHLY)
                .currentPeriodStart(Instant.now())
                .currentPeriodEnd(Instant.now().plusSeconds(86400 * 30))
                .build();

        subTenantC = Subscription.builder()
                .id(UUID.randomUUID())
                .tenant(tenantC)
                .plan(starterPlan)
                .status(SubscriptionStatus.SUSPENDED)
                .billingCycle(BillingCycle.MONTHLY)
                .currentPeriodStart(Instant.now().minusSeconds(86400 * 40))
                .currentPeriodEnd(Instant.now().minusSeconds(86400 * 10))
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(UUID tenantId, UUID userId, String email) {
        UserPrincipal principal = UserPrincipal.builder()
                .userId(userId)
                .tenantId(tenantId)
                .email(email)
                .roles(List.of("TENANT_ADMIN"))
                .isOwner(false)
                .build();

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    // ─────────────────────────────────────────────────────────────
    // 1. Tenant A has Payroll entitlement & access allowed
    // ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Gate 1: Tenant A on Starter plan has Payroll entitlement and passes validation")
    void shouldAllowPayrollAccessForTenantA() {
        when(subscriptionRepository.findActiveOrTrialingListByTenantId(tenantA.getId()))
                .thenReturn(List.of(subTenantA));

        // Direct Service validation
        boolean hasPayroll = entitlementService.isFeatureEnabled(tenantA.getId(), FeatureCodes.MODULE_PAYROLL);
        assertThat(hasPayroll).isTrue();

        assertDoesNotThrow(() ->
                entitlementService.validateFeatureAccess(tenantA.getId(), FeatureCodes.MODULE_PAYROLL));

        // SpEL Evaluator validation via Security Context
        authenticateAs(tenantA.getId(), UUID.randomUUID(), "admin@alpha.com");
        boolean spelResult = securityEvaluator.hasFeature(FeatureCodes.MODULE_PAYROLL);
        assertThat(spelResult).isTrue();
    }

    // ─────────────────────────────────────────────────────────────
    // 2 & 3. Tenant B does NOT have Payroll & rejected with 403 Forbidden
    // ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Gate 2 & 3: Tenant B on Free plan does NOT have Payroll entitlement; access rejected with 403 Forbidden")
    void shouldRejectPayrollAccessForTenantB() {
        when(subscriptionRepository.findActiveOrTrialingListByTenantId(tenantB.getId()))
                .thenReturn(List.of(subTenantB));

        // Direct Service validation
        boolean hasPayroll = entitlementService.isFeatureEnabled(tenantB.getId(), FeatureCodes.MODULE_PAYROLL);
        assertThat(hasPayroll).isFalse();

        assertThatThrownBy(() ->
                entitlementService.validateFeatureAccess(tenantB.getId(), FeatureCodes.MODULE_PAYROLL))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(appEx.getMessage()).contains("not included in your current subscription plan");
                });

        // Even if user in Tenant B has user permission 'payroll.view' in their token,
        // the entitlement evaluator must return false!
        authenticateAs(tenantB.getId(), UUID.randomUUID(), "hacker@beta.com");
        boolean spelResult = securityEvaluator.hasFeature(FeatureCodes.MODULE_PAYROLL);
        assertThat(spelResult).isFalse();
    }

    // ─────────────────────────────────────────────────────────────
    // 4. Employee limit enforcement
    // ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Gate 4: Employee limit is enforced strictly (allowed under cap, rejected when exceeded)")
    void shouldStrictlyEnforceEmployeeLimit() {
        when(subscriptionRepository.findActiveOrTrialingListByTenantId(tenantB.getId()))
                .thenReturn(List.of(subTenantB)); // Free plan limit = 5

        // Current count is 4 out of 5
        when(usageTrackingService.getCurrentUsage(tenantB.getId(), FeatureCodes.MAX_EMPLOYEES))
                .thenReturn(4L);

        // Can add 1 more (4 + 1 = 5 <= 5) -> Allowed
        boolean canAddOne = entitlementService.canConsume(tenantB.getId(), FeatureCodes.MAX_EMPLOYEES, 1L);
        assertThat(canAddOne).isTrue();
        assertDoesNotThrow(() ->
                entitlementService.validateLimit(tenantB.getId(), FeatureCodes.MAX_EMPLOYEES, 1L));

        // SpEL Evaluator check
        authenticateAs(tenantB.getId(), UUID.randomUUID(), "admin@beta.com");
        assertThat(securityEvaluator.checkLimit(FeatureCodes.MAX_EMPLOYEES, 1L)).isTrue();

        // Trying to add 2 more (4 + 2 = 6 > 5) -> Rejected with 409 Conflict
        boolean canAddTwo = entitlementService.canConsume(tenantB.getId(), FeatureCodes.MAX_EMPLOYEES, 2L);
        assertThat(canAddTwo).isFalse();
        assertThat(securityEvaluator.checkLimit(FeatureCodes.MAX_EMPLOYEES, 2L)).isFalse();

        assertThatThrownBy(() ->
                entitlementService.validateLimit(tenantB.getId(), FeatureCodes.MAX_EMPLOYEES, 2L))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(appEx.getMessage()).contains("Plan limit exceeded for MAX_EMPLOYEES");
                });
    }

    // ─────────────────────────────────────────────────────────────
    // 5. Suspended subscription policy
    // ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Gate 5: Suspended subscription rejects all feature access with 402 PAYMENT_REQUIRED")
    void shouldRejectAccessForSuspendedSubscription() {
        when(subscriptionRepository.findSuspendedListByTenantId(tenantC.getId()))
                .thenReturn(List.of(subTenantC));

        assertThatThrownBy(() ->
                entitlementService.validateFeatureAccess(tenantC.getId(), FeatureCodes.MODULE_PAYROLL))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.PAYMENT_REQUIRED);
                    assertThat(appEx.getMessage()).contains("currently suspended");
                });
    }

    // ─────────────────────────────────────────────────────────────
    // 6. Independence of Entitlement and User RBAC
    // ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Gate 6: Entitlement and User Permissions operate independently (Subscription is orthogonal to RBAC)")
    void shouldDemonstrateIndependenceOfEntitlementAndRbac() {
        // Scenario A: User HAS user-level role (e.g. TENANT_ADMIN / ACCOUNTANT), but Tenant Plan DOES NOT have feature entitlement
        when(subscriptionRepository.findActiveOrTrialingListByTenantId(tenantB.getId()))
                .thenReturn(List.of(subTenantB)); // Free plan, no Payroll

        authenticateAs(tenantB.getId(), UUID.randomUUID(), "superhr@beta.com");
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        boolean userHasAdminRole = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TENANT_ADMIN"));
        assertThat(userHasAdminRole).isTrue();

        // But Entitlement check rejects because the tenant company's subscription plan does not include Payroll!
        boolean tenantHasFeature = securityEvaluator.hasFeature(FeatureCodes.MODULE_PAYROLL);
        assertThat(tenantHasFeature).isFalse();

        // Both must be satisfied for full operation
        boolean combinedGate = userHasAdminRole && tenantHasFeature;
        assertThat(combinedGate).isFalse();
    }
}
