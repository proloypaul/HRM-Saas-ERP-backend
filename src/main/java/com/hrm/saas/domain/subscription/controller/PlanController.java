package com.hrm.saas.domain.subscription.controller;

import com.hrm.saas.common.constants.ApiRoutes;
import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.domain.subscription.dto.request.CreatePlanRequest;
import com.hrm.saas.domain.subscription.dto.request.UpdatePlanRequest;
import com.hrm.saas.domain.subscription.dto.response.PlanResponse;
import com.hrm.saas.domain.subscription.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Subscription Plans", description = "SaaS Pricing Plans & Feature Catalog Management")
public class PlanController {

    private final PlanService planService;

    @GetMapping(ApiRoutes.Subscription.PLANS + "/public")
    @Operation(summary = "Get all publicly available subscription plans (no auth required)")
    public ResponseEntity<ApiResponse<List<PlanResponse>>> getPublicPlans() {
        List<PlanResponse> plans = planService.getPublicPlans();
        return ResponseEntity.ok(ApiResponse.success(plans));
    }

    @GetMapping(ApiRoutes.Subscription.PLANS)
    @Operation(summary = "Get all active subscription plans (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<List<PlanResponse>>> getAllPlans() {
        List<PlanResponse> plans = planService.getAllActivePlans();
        return ResponseEntity.ok(ApiResponse.success(plans));
    }

    @GetMapping(ApiRoutes.Subscription.PLANS + ApiRoutes.Subscription.PLAN_BY_ID)
    @Operation(summary = "Get subscription plan details by ID")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<PlanResponse>> getPlanById(@PathVariable UUID id) {
        PlanResponse plan = planService.getPlanById(id);
        return ResponseEntity.ok(ApiResponse.success(plan));
    }

    @GetMapping(ApiRoutes.Subscription.PLANS + ApiRoutes.Subscription.PLAN_BY_CODE)
    @Operation(summary = "Get subscription plan details by Code")
    public ResponseEntity<ApiResponse<PlanResponse>> getPlanByCode(@PathVariable String code) {
        PlanResponse plan = planService.getPlanByCode(code);
        return ResponseEntity.ok(ApiResponse.success(plan));
    }

    @PostMapping(ApiRoutes.Subscription.PLANS)
    @Operation(summary = "Create a new subscription plan (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<PlanResponse>> createPlan(@Valid @RequestBody CreatePlanRequest request) {
        PlanResponse plan = planService.createPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(plan, "Subscription plan created successfully"));
    }

    @PutMapping(ApiRoutes.Subscription.PLANS + ApiRoutes.Subscription.PLAN_BY_ID)
    @Operation(summary = "Update an existing subscription plan (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<PlanResponse>> updatePlan(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePlanRequest request
    ) {
        PlanResponse plan = planService.updatePlan(id, request);
        return ResponseEntity.ok(ApiResponse.success(plan, "Subscription plan updated successfully"));
    }

    @DeleteMapping(ApiRoutes.Subscription.PLANS + ApiRoutes.Subscription.PLAN_BY_ID)
    @Operation(summary = "Deactivate a subscription plan (Platform Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivatePlan(@PathVariable UUID id) {
        planService.deactivatePlan(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Subscription plan deactivated successfully"));
    }
}
