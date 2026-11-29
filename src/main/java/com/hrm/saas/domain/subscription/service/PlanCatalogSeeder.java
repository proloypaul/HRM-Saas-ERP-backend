package com.hrm.saas.domain.subscription.service;

import com.hrm.saas.domain.subscription.constant.FeatureCodes;
import com.hrm.saas.domain.subscription.constant.PlanCodes;
import com.hrm.saas.domain.subscription.entity.Plan;
import com.hrm.saas.domain.subscription.entity.PlanFeature;
import com.hrm.saas.domain.subscription.enums.FeatureType;
import com.hrm.saas.domain.subscription.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanCatalogSeeder {

    private final PlanRepository planRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDefaultPlans() {
        if (planRepository.count() > 0) {
            log.info("Subscription plans already present. Skipping default seeding.");
            return;
        }

        log.info("Seeding default SaaS subscription plans...");

        // 1. FREE PLAN
        Plan freePlan = Plan.builder()
                .code(PlanCodes.FREE)
                .name("Free Tier")
                .description("Essential tools for micro-teams and startups")
                .priceMonthly(BigDecimal.ZERO)
                .priceYearly(BigDecimal.ZERO)
                .currency("BDT")
                .isActive(true)
                .isPublic(true)
                .trialDays(0)
                .sortOrder(1)
                .build();

        freePlan.addFeature(createFeature(FeatureCodes.MODULE_EMPLOYEE, FeatureType.BOOLEAN, true, null, "Employee profile management"));
        freePlan.addFeature(createFeature(FeatureCodes.MODULE_ATTENDANCE, FeatureType.BOOLEAN, true, null, "Daily attendance check-ins"));
        freePlan.addFeature(createFeature(FeatureCodes.MODULE_LEAVE, FeatureType.BOOLEAN, true, null, "Basic leave applications"));
        freePlan.addFeature(createFeature(FeatureCodes.MODULE_PAYROLL, FeatureType.BOOLEAN, false, null, "Payroll disabled on Free"));
        freePlan.addFeature(createFeature(FeatureCodes.MODULE_ROLE_MANAGEMENT, FeatureType.BOOLEAN, false, null, "Custom roles disabled"));
        freePlan.addFeature(createFeature(FeatureCodes.MODULE_CUSTOM_DOMAIN, FeatureType.BOOLEAN, false, null, "Custom domain disabled"));
        freePlan.addFeature(createFeature(FeatureCodes.MAX_EMPLOYEES, FeatureType.NUMERIC_LIMIT, true, 10L, "Up to 10 active employees"));
        freePlan.addFeature(createFeature(FeatureCodes.MAX_CUSTOM_ROLES, FeatureType.NUMERIC_LIMIT, true, 0L, "No custom roles"));
        freePlan.addFeature(createFeature(FeatureCodes.MAX_STORAGE_MB, FeatureType.NUMERIC_LIMIT, true, 500L, "500 MB storage"));

        planRepository.save(freePlan);

        // 2. STARTER PLAN
        Plan starterPlan = Plan.builder()
                .code(PlanCodes.STARTER)
                .name("Starter")
                .description("Ideal for small growing businesses")
                .priceMonthly(BigDecimal.valueOf(1500))
                .priceYearly(BigDecimal.valueOf(15000))
                .currency("BDT")
                .isActive(true)
                .isPublic(true)
                .trialDays(14)
                .sortOrder(2)
                .build();

        starterPlan.addFeature(createFeature(FeatureCodes.MODULE_EMPLOYEE, FeatureType.BOOLEAN, true, null, "Employee profile management"));
        starterPlan.addFeature(createFeature(FeatureCodes.MODULE_ATTENDANCE, FeatureType.BOOLEAN, true, null, "Advanced attendance tracking"));
        starterPlan.addFeature(createFeature(FeatureCodes.MODULE_LEAVE, FeatureType.BOOLEAN, true, null, "Full leave approvals"));
        starterPlan.addFeature(createFeature(FeatureCodes.MODULE_PAYROLL, FeatureType.BOOLEAN, true, null, "Payroll and compensation"));
        starterPlan.addFeature(createFeature(FeatureCodes.MODULE_ROLE_MANAGEMENT, FeatureType.BOOLEAN, false, null, "Custom roles disabled"));
        starterPlan.addFeature(createFeature(FeatureCodes.MODULE_CUSTOM_DOMAIN, FeatureType.BOOLEAN, false, null, "Custom domain disabled"));
        starterPlan.addFeature(createFeature(FeatureCodes.MAX_EMPLOYEES, FeatureType.NUMERIC_LIMIT, true, 30L, "Up to 30 active employees"));
        starterPlan.addFeature(createFeature(FeatureCodes.MAX_CUSTOM_ROLES, FeatureType.NUMERIC_LIMIT, true, 0L, "No custom roles"));
        starterPlan.addFeature(createFeature(FeatureCodes.MAX_STORAGE_MB, FeatureType.NUMERIC_LIMIT, true, 2048L, "2 GB storage"));

        planRepository.save(starterPlan);

        // 3. PRO PLAN
        Plan proPlan = Plan.builder()
                .code(PlanCodes.PRO)
                .name("Professional")
                .description("Advanced capabilities for mid-size companies")
                .priceMonthly(BigDecimal.valueOf(4500))
                .priceYearly(BigDecimal.valueOf(45000))
                .currency("BDT")
                .isActive(true)
                .isPublic(true)
                .trialDays(14)
                .sortOrder(3)
                .build();

        proPlan.addFeature(createFeature(FeatureCodes.MODULE_EMPLOYEE, FeatureType.BOOLEAN, true, null, "Full employee directory"));
        proPlan.addFeature(createFeature(FeatureCodes.MODULE_ATTENDANCE, FeatureType.BOOLEAN, true, null, "Attendance with shifts"));
        proPlan.addFeature(createFeature(FeatureCodes.MODULE_LEAVE, FeatureType.BOOLEAN, true, null, "Multi-level leave approval"));
        proPlan.addFeature(createFeature(FeatureCodes.MODULE_PAYROLL, FeatureType.BOOLEAN, true, null, "Full payroll calculation and disbursement"));
        proPlan.addFeature(createFeature(FeatureCodes.MODULE_ROLE_MANAGEMENT, FeatureType.BOOLEAN, true, null, "Custom role configuration"));
        proPlan.addFeature(createFeature(FeatureCodes.MODULE_CUSTOM_DOMAIN, FeatureType.BOOLEAN, false, null, "Custom domain disabled"));
        proPlan.addFeature(createFeature(FeatureCodes.MAX_EMPLOYEES, FeatureType.NUMERIC_LIMIT, true, 100L, "Up to 100 active employees"));
        proPlan.addFeature(createFeature(FeatureCodes.MAX_CUSTOM_ROLES, FeatureType.NUMERIC_LIMIT, true, 10L, "Up to 10 custom roles"));
        proPlan.addFeature(createFeature(FeatureCodes.MAX_STORAGE_MB, FeatureType.NUMERIC_LIMIT, true, 10240L, "10 GB storage"));

        planRepository.save(proPlan);

        // 4. ENTERPRISE PLAN
        Plan enterprisePlan = Plan.builder()
                .code(PlanCodes.ENTERPRISE)
                .name("Enterprise")
                .description("Unlimited scale, custom domain, and dedicated support")
                .priceMonthly(BigDecimal.valueOf(12000))
                .priceYearly(BigDecimal.valueOf(120000))
                .currency("BDT")
                .isActive(true)
                .isPublic(true)
                .trialDays(30)
                .sortOrder(4)
                .build();

        enterprisePlan.addFeature(createFeature(FeatureCodes.MODULE_EMPLOYEE, FeatureType.BOOLEAN, true, null, "Unlimited directory"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MODULE_ATTENDANCE, FeatureType.BOOLEAN, true, null, "Biometric integration"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MODULE_LEAVE, FeatureType.BOOLEAN, true, null, "Unlimited leave workflows"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MODULE_PAYROLL, FeatureType.BOOLEAN, true, null, "Multi-tier payroll"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MODULE_ROLE_MANAGEMENT, FeatureType.BOOLEAN, true, null, "Unlimited custom roles"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MODULE_CUSTOM_DOMAIN, FeatureType.BOOLEAN, true, null, "Custom company domain support"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MODULE_ADVANCED_ANALYTICS, FeatureType.BOOLEAN, true, null, "Executive reports"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MAX_EMPLOYEES, FeatureType.NUMERIC_LIMIT, true, -1L, "Unlimited employees"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MAX_CUSTOM_ROLES, FeatureType.NUMERIC_LIMIT, true, -1L, "Unlimited custom roles"));
        enterprisePlan.addFeature(createFeature(FeatureCodes.MAX_STORAGE_MB, FeatureType.NUMERIC_LIMIT, true, -1L, "Unlimited storage"));

        planRepository.save(enterprisePlan);

        log.info("Default SaaS subscription plans successfully seeded: FREE, STARTER, PRO, ENTERPRISE.");
    }

    private PlanFeature createFeature(String code, FeatureType type, boolean enabled, Long limit, String desc) {
        return PlanFeature.builder()
                .featureCode(code)
                .featureType(type)
                .isEnabled(enabled)
                .limitValue(limit)
                .isOverageAllowed(false)
                .description(desc)
                .build();
    }
}
