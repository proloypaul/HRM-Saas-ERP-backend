package com.hrm.saas.domain.subscription.service;

import com.hrm.saas.domain.subscription.dto.request.CreatePlanRequest;
import com.hrm.saas.domain.subscription.dto.request.UpdatePlanRequest;
import com.hrm.saas.domain.subscription.dto.response.PlanResponse;

import java.util.List;
import java.util.UUID;

public interface PlanService {

    PlanResponse createPlan(CreatePlanRequest request);

    PlanResponse updatePlan(UUID planId, UpdatePlanRequest request);

    PlanResponse getPlanById(UUID planId);

    PlanResponse getPlanByCode(String code);

    List<PlanResponse> getAllActivePlans();

    List<PlanResponse> getPublicPlans();

    void deactivatePlan(UUID planId);
}
