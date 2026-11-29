package com.hrm.saas.domain.subscription.dto.response;

import com.hrm.saas.domain.subscription.enums.BillingCycle;
import com.hrm.saas.domain.subscription.enums.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {
    private UUID id;
    private UUID tenantId;
    private String tenantName;
    private PlanResponse plan;
    private SubscriptionStatus status;
    private BillingCycle billingCycle;
    private Instant startsAt;
    private Instant currentPeriodStart;
    private Instant currentPeriodEnd;
    private Instant trialEndsAt;
    private Instant canceledAt;
    private Instant suspendedAt;
    private String cancellationReason;
    private Boolean cancelAtPeriodEnd;
    private PlanResponse nextPlan;
    private Instant createdAt;
}
