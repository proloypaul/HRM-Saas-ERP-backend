package com.hrm.saas.domain.subscription.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private BigDecimal priceMonthly;
    private BigDecimal priceYearly;
    private String currency;
    private Boolean isActive;
    private Boolean isPublic;
    private Integer trialDays;
    private Integer sortOrder;
    private List<PlanFeatureResponse> features;
    private Instant createdAt;
    private Instant updatedAt;
}
