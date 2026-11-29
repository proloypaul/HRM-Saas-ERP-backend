package com.hrm.saas.domain.subscription.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePlanRequest {

    @NotBlank(message = "Plan name is required")
    @Size(min = 2, max = 100, message = "Plan name must be between 2 and 100 characters")
    private String name;

    private String description;

    @NotNull(message = "Monthly price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Monthly price must be non-negative")
    private BigDecimal priceMonthly;

    @NotNull(message = "Yearly price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Yearly price must be non-negative")
    private BigDecimal priceYearly;

    private String currency;

    private Boolean isActive;

    private Boolean isPublic;

    private Integer trialDays;

    private Integer sortOrder;

    @Valid
    private List<PlanFeatureRequest> features;
}
