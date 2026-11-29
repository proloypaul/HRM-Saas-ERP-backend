package com.hrm.saas.domain.subscription.controller;

import com.hrm.saas.common.constants.ApiRoutes;
import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.subscription.dto.request.AssignPlanRequest;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionResponse;
import com.hrm.saas.domain.subscription.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Platform Subscriptions", description = "Platform Admin Operations for Tenant Subscriptions")
public class PlatformSubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping(ApiRoutes.Subscription.PLATFORM_SUBSCRIPTIONS + "/{tenantId}/assign")
    @Operation(summary = "Assign a subscription plan to a tenant (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> assignPlan(
            @PathVariable UUID tenantId,
            @Valid @RequestBody AssignPlanRequest request
    ) {
        SubscriptionResponse response = subscriptionService.assignPlanToTenant(tenantId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Plan assigned to tenant successfully"));
    }

    @PostMapping(ApiRoutes.Subscription.PLATFORM_SUBSCRIPTIONS + "/{tenantId}/activate")
    @Operation(summary = "Activate a suspended/trialing subscription (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> activateSubscription(@PathVariable UUID tenantId) {
        SubscriptionResponse response = subscriptionService.activateSubscription(tenantId);
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription activated successfully"));
    }

    @PostMapping(ApiRoutes.Subscription.PLATFORM_SUBSCRIPTIONS + "/{tenantId}/suspend")
    @Operation(summary = "Suspend a tenant subscription (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> suspendSubscription(
            @PathVariable UUID tenantId,
            @RequestParam(defaultValue = "Suspended by platform administrator") String reason
    ) {
        SubscriptionResponse response = subscriptionService.suspendSubscription(tenantId, reason);
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription suspended successfully"));
    }

    @GetMapping(ApiRoutes.Subscription.PLATFORM_SUBSCRIPTIONS + "/{tenantId}/history")
    @Operation(summary = "Get tenant subscription audit history (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getSubscriptionHistory(@PathVariable UUID tenantId) {
        List<SubscriptionResponse> history = subscriptionService.getTenantSubscriptionHistory(tenantId);
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
