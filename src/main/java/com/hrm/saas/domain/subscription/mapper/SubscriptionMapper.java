package com.hrm.saas.domain.subscription.mapper;

import com.hrm.saas.domain.subscription.dto.request.CreatePlanRequest;
import com.hrm.saas.domain.subscription.dto.request.PlanFeatureRequest;
import com.hrm.saas.domain.subscription.dto.response.*;
import com.hrm.saas.domain.subscription.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class SubscriptionMapper {

    public Plan toPlanEntity(CreatePlanRequest request) {
        if (request == null) return null;

        Plan plan = Plan.builder()
                .code(request.getCode().trim().toUpperCase())
                .name(request.getName().trim())
                .description(request.getDescription())
                .priceMonthly(request.getPriceMonthly())
                .priceYearly(request.getPriceYearly())
                .currency(request.getCurrency() != null ? request.getCurrency() : "BDT")
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : true)
                .trialDays(request.getTrialDays() != null ? request.getTrialDays() : 14)
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .build();

        if (request.getFeatures() != null) {
            for (PlanFeatureRequest fReq : request.getFeatures()) {
                PlanFeature feature = toPlanFeatureEntity(fReq);
                plan.addFeature(feature);
            }
        }
        return plan;
    }

    public PlanFeature toPlanFeatureEntity(PlanFeatureRequest request) {
        if (request == null) return null;
        return PlanFeature.builder()
                .featureCode(request.getFeatureCode().trim().toUpperCase())
                .featureType(request.getFeatureType())
                .isEnabled(request.getIsEnabled() != null ? request.getIsEnabled() : true)
                .limitValue(request.getLimitValue())
                .isOverageAllowed(request.getIsOverageAllowed() != null ? request.getIsOverageAllowed() : false)
                .description(request.getDescription())
                .build();
    }

    public PlanResponse toPlanResponse(Plan plan) {
        if (plan == null) return null;

        List<PlanFeatureResponse> features = plan.getFeatures() != null
                ? plan.getFeatures().stream().map(this::toPlanFeatureResponse).toList()
                : Collections.emptyList();

        return PlanResponse.builder()
                .id(plan.getId())
                .code(plan.getCode())
                .name(plan.getName())
                .description(plan.getDescription())
                .priceMonthly(plan.getPriceMonthly())
                .priceYearly(plan.getPriceYearly())
                .currency(plan.getCurrency())
                .isActive(plan.getIsActive())
                .isPublic(plan.getIsPublic())
                .trialDays(plan.getTrialDays())
                .sortOrder(plan.getSortOrder())
                .features(features)
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .build();
    }

    public PlanFeatureResponse toPlanFeatureResponse(PlanFeature feature) {
        if (feature == null) return null;
        return PlanFeatureResponse.builder()
                .id(feature.getId())
                .featureCode(feature.getFeatureCode())
                .featureType(feature.getFeatureType())
                .isEnabled(feature.getIsEnabled())
                .limitValue(feature.getLimitValue())
                .isOverageAllowed(feature.getIsOverageAllowed())
                .description(feature.getDescription())
                .build();
    }

    public SubscriptionResponse toSubscriptionResponse(Subscription sub) {
        if (sub == null) return null;

        return SubscriptionResponse.builder()
                .id(sub.getId())
                .tenantId(sub.getTenant() != null ? sub.getTenant().getId() : null)
                .tenantName(sub.getTenant() != null ? sub.getTenant().getName() : null)
                .plan(toPlanResponse(sub.getPlan()))
                .status(sub.getStatus())
                .billingCycle(sub.getBillingCycle())
                .startsAt(sub.getStartsAt())
                .currentPeriodStart(sub.getCurrentPeriodStart())
                .currentPeriodEnd(sub.getCurrentPeriodEnd())
                .trialEndsAt(sub.getTrialEndsAt())
                .canceledAt(sub.getCanceledAt())
                .suspendedAt(sub.getSuspendedAt())
                .cancellationReason(sub.getCancellationReason())
                .cancelAtPeriodEnd(sub.getCancelAtPeriodEnd())
                .nextPlan(toPlanResponse(sub.getNextPlan()))
                .createdAt(sub.getCreatedAt())
                .build();
    }

    public SubscriptionInvoiceResponse toInvoiceResponse(SubscriptionInvoice invoice) {
        if (invoice == null) return null;
        return SubscriptionInvoiceResponse.builder()
                .id(invoice.getId())
                .subscriptionId(invoice.getSubscription() != null ? invoice.getSubscription().getId() : null)
                .tenantId(invoice.getTenant() != null ? invoice.getTenant().getId() : null)
                .invoiceNumber(invoice.getInvoiceNumber())
                .status(invoice.getStatus())
                .subtotal(invoice.getSubtotal())
                .tax(invoice.getTax())
                .discount(invoice.getDiscount())
                .total(invoice.getTotal())
                .currency(invoice.getCurrency())
                .periodStart(invoice.getPeriodStart())
                .periodEnd(invoice.getPeriodEnd())
                .dueDate(invoice.getDueDate())
                .paidAt(invoice.getPaidAt())
                .paymentMethod(invoice.getPaymentMethod())
                .paymentReference(invoice.getPaymentReference())
                .invoiceUrl(invoice.getInvoiceUrl())
                .createdAt(invoice.getCreatedAt())
                .build();
    }

    public SubscriptionUsageResponse toUsageResponse(SubscriptionUsage usage) {
        if (usage == null) return null;

        Double percentage = null;
        if (usage.getAllocatedLimit() != null && usage.getAllocatedLimit() > 0) {
            percentage = (usage.getCurrentValue().doubleValue() / usage.getAllocatedLimit().doubleValue()) * 100.0;
        }

        return SubscriptionUsageResponse.builder()
                .id(usage.getId())
                .subscriptionId(usage.getSubscription() != null ? usage.getSubscription().getId() : null)
                .tenantId(usage.getTenant() != null ? usage.getTenant().getId() : null)
                .featureCode(usage.getFeatureCode())
                .currentValue(usage.getCurrentValue())
                .allocatedLimit(usage.getAllocatedLimit())
                .percentageUsed(percentage)
                .periodStart(usage.getPeriodStart())
                .periodEnd(usage.getPeriodEnd())
                .lastRecordedAt(usage.getLastRecordedAt())
                .build();
    }
}
