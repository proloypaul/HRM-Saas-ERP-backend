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
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePlanRequest {

    @NotBlank(message = "Plan code is required")
    @Size(min = 2, max = 50, message = "Plan code must be between 2 and 50 characters")
    private String code;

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

    @Builder.Default
    private String currency = "BDT";

    @Builder.Default
    private Boolean isActive = true;

    @Builder.Default
    private Boolean isPublic = true;

    @Builder.Default
    private Integer trialDays = 14;

    @Builder.Default
    private Integer sortOrder = 0;

    @Valid
    @Builder.Default
    private List<PlanFeatureRequest> features = new ArrayList<>();
}
