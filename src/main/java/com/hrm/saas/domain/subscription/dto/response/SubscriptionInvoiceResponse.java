package com.hrm.saas.domain.subscription.dto.response;

import com.hrm.saas.domain.subscription.enums.InvoiceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionInvoiceResponse {
    private UUID id;
    private UUID subscriptionId;
    private UUID tenantId;
    private String invoiceNumber;
    private InvoiceStatus status;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal discount;
    private BigDecimal total;
    private String currency;
    private Instant periodStart;
    private Instant periodEnd;
    private Instant dueDate;
    private Instant paidAt;
    private String paymentMethod;
    private String paymentReference;
    private String invoiceUrl;
    private Instant createdAt;
}
