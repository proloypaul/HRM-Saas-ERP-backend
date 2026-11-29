package com.hrm.saas.domain.subscription.service;

import com.hrm.saas.domain.subscription.dto.request.AssignPlanRequest;
import com.hrm.saas.domain.subscription.dto.request.CancelSubscriptionRequest;
import com.hrm.saas.domain.subscription.dto.request.ChangeSubscriptionPlanRequest;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionInvoiceResponse;
import com.hrm.saas.domain.subscription.dto.response.SubscriptionResponse;
import com.hrm.saas.domain.tenant.entity.Tenant;

import java.util.List;
import java.util.UUID;

public interface SubscriptionService {

    SubscriptionResponse assignPlanToTenant(UUID tenantId, AssignPlanRequest request);

    SubscriptionResponse initializeDefaultSubscriptionForTenant(Tenant tenant);

    SubscriptionResponse changePlan(UUID tenantId, ChangeSubscriptionPlanRequest request);

    SubscriptionResponse activateSubscription(UUID tenantId);

    SubscriptionResponse suspendSubscription(UUID tenantId, String reason);

    SubscriptionResponse cancelSubscription(UUID tenantId, CancelSubscriptionRequest request);

    SubscriptionResponse getActiveSubscription(UUID tenantId);

    List<SubscriptionResponse> getTenantSubscriptionHistory(UUID tenantId);

    List<SubscriptionInvoiceResponse> getTenantInvoices(UUID tenantId);
}
