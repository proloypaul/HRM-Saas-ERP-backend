package com.hrm.saas.domain.subscription.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.subscription.dto.request.CreatePlanRequest;
import com.hrm.saas.domain.subscription.dto.request.PlanFeatureRequest;
import com.hrm.saas.domain.subscription.dto.request.UpdatePlanRequest;
import com.hrm.saas.domain.subscription.dto.response.PlanResponse;
import com.hrm.saas.domain.subscription.entity.Plan;
import com.hrm.saas.domain.subscription.entity.PlanFeature;
import com.hrm.saas.domain.subscription.mapper.SubscriptionMapper;
import com.hrm.saas.domain.subscription.repository.PlanFeatureRepository;
import com.hrm.saas.domain.subscription.repository.PlanRepository;
import com.hrm.saas.domain.subscription.service.PlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;
    private final PlanFeatureRepository planFeatureRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Override
    @Transactional
    public PlanResponse createPlan(CreatePlanRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (planRepository.existsByCode(code)) {
            throw new AppException("A subscription plan with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }

        Plan plan = subscriptionMapper.toPlanEntity(request);
        Plan saved = planRepository.save(plan);
        log.info("Created new SaaS subscription plan '{}' with {} features", saved.getCode(), saved.getFeatures().size());
        return subscriptionMapper.toPlanResponse(saved);
    }

    @Override
    @Transactional
    public PlanResponse updatePlan(UUID planId, UpdatePlanRequest request) {
        Plan plan = planRepository.findByIdWithFeatures(planId)
                .orElseThrow(() -> new AppException("Plan not found with ID: " + planId, HttpStatus.NOT_FOUND));

        plan.setName(request.getName().trim());
        plan.setDescription(request.getDescription());
        plan.setPriceMonthly(request.getPriceMonthly());
        plan.setPriceYearly(request.getPriceYearly());
        if (request.getCurrency() != null) plan.setCurrency(request.getCurrency());
        if (request.getIsActive() != null) plan.setIsActive(request.getIsActive());
        if (request.getIsPublic() != null) plan.setIsPublic(request.getIsPublic());
        if (request.getTrialDays() != null) plan.setTrialDays(request.getTrialDays());
        if (request.getSortOrder() != null) plan.setSortOrder(request.getSortOrder());

        if (request.getFeatures() != null) {
            plan.getFeatures().clear();
            for (PlanFeatureRequest fReq : request.getFeatures()) {
                PlanFeature feature = subscriptionMapper.toPlanFeatureEntity(fReq);
                plan.addFeature(feature);
            }
        }

        Plan updated = planRepository.save(plan);
        log.info("Updated subscription plan '{}'", updated.getCode());
        return subscriptionMapper.toPlanResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponse getPlanById(UUID planId) {
        Plan plan = planRepository.findByIdWithFeatures(planId)
                .orElseThrow(() -> new AppException("Plan not found with ID: " + planId, HttpStatus.NOT_FOUND));
        return subscriptionMapper.toPlanResponse(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponse getPlanByCode(String code) {
        Plan plan = planRepository.findByCodeWithFeatures(code.trim().toUpperCase())
                .orElseThrow(() -> new AppException("Plan not found with code: " + code, HttpStatus.NOT_FOUND));
        return subscriptionMapper.toPlanResponse(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> getAllActivePlans() {
        return planRepository.findAllActiveWithFeatures().stream()
                .map(subscriptionMapper::toPlanResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> getPublicPlans() {
        return planRepository.findByIsActiveTrueAndIsPublicTrueOrderBySortOrderAsc().stream()
                .map(p -> planRepository.findByIdWithFeatures(p.getId()).orElse(p))
                .map(subscriptionMapper::toPlanResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deactivatePlan(UUID planId) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new AppException("Plan not found with ID: " + planId, HttpStatus.NOT_FOUND));
        plan.setIsActive(false);
        planRepository.save(plan);
        log.info("Deactivated plan '{}'", plan.getCode());
    }
}
