package com.hrm.saas.domain.subscription.dto.request;

import com.hrm.saas.domain.subscription.enums.BillingCycle;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeSubscriptionPlanRequest {

    @NotNull(message = "Target Plan ID is required")
    private UUID newPlanId;

    @Builder.Default
    private BillingCycle billingCycle = BillingCycle.MONTHLY;

    @Builder.Default
    private Boolean immediate = true;
}
