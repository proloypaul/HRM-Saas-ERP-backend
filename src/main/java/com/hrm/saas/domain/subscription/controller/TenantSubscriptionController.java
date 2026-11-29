package com.hrm.saas.domain.subscription.controller;

import com.hrm.saas.common.constants.ApiRoutes;
import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.subscription.dto.request.CancelSubscriptionRequest;
import com.hrm.saas.domain.subscription.dto.request.ChangeSubscriptionPlanRequest;
import com.hrm.saas.domain.subscription.dto.response.EntitlementSummaryResponse;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionInvoiceResponse;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionResponse;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionUsageResponse;
import com.hrm.saas.domain.subscription.service.EntitlementService;
import com.hrm.saas.domain.subscription.service.SubscriptionService;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tenant Subscription", description = "Tenant-Facing Subscription, Invoices & Feature Entitlements")
public class TenantSubscriptionController {

    private final SubscriptionService subscriptionService;
    private final EntitlementService entitlementService;
    private final UsageTrackingService usageTrackingService;

    @GetMapping(ApiRoutes.Subscription.TENANT_SUBSCRIPTION)
    @Operation(summary = "Get active subscription details for active workspace")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getMySubscription(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        SubscriptionResponse response = subscriptionService.getActiveSubscription(principal.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping(ApiRoutes.Subscription.TENANT_SUBSCRIPTION + ApiRoutes.Subscription.CHANGE_PLAN)
    @Operation(summary = "Upgrade or downgrade current subscription plan (Owner/Tenant Admin)")
    @PreAuthorize("isAuthenticated() and (hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update'))")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> changePlan(
            @Valid @RequestBody ChangeSubscriptionPlanRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        SubscriptionResponse response = subscriptionService.changePlan(principal.getTenantId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Plan updated successfully"));
    }

    @PostMapping(ApiRoutes.Subscription.TENANT_SUBSCRIPTION + ApiRoutes.Subscription.CANCEL)
    @Operation(summary = "Cancel subscription at period end or immediately (Owner only)")
    @PreAuthorize("isAuthenticated() and (hasRole('TENANT_ADMIN') or @perm.has('tenant.settings.update'))")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancelSubscription(
            @Valid @RequestBody CancelSubscriptionRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        SubscriptionResponse response = subscriptionService.cancelSubscription(principal.getTenantId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription cancellation request processed"));
    }

    @GetMapping(ApiRoutes.Subscription.TENANT_SUBSCRIPTION + ApiRoutes.Subscription.INVOICES)
    @Operation(summary = "Get all subscription invoices and billing history for workspace")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SubscriptionInvoiceResponse>>> getInvoices(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<SubscriptionInvoiceResponse> invoices = subscriptionService.getTenantInvoices(principal.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(invoices));
    }

    @GetMapping(ApiRoutes.Subscription.TENANT_SUBSCRIPTION + ApiRoutes.Subscription.USAGES)
    @Operation(summary = "Get current usage and quotas for workspace")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SubscriptionUsageResponse>>> getUsages(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<SubscriptionUsageResponse> usages = usageTrackingService.getTenantUsages(principal.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(usages));
    }

    @GetMapping(ApiRoutes.Subscription.TENANT_SUBSCRIPTION + ApiRoutes.Subscription.ENTITLEMENTS)
    @Operation(summary = "Get full feature entitlement & quota matrix for current workspace")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<EntitlementSummaryResponse>> getEntitlementSummary(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        EntitlementSummaryResponse summary = entitlementService.getTenantEntitlementSummary(principal.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(summary));
    }
}
