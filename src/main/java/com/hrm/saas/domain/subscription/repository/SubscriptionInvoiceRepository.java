package com.hrm.saas.domain.subscription.repository;

import com.hrm.saas.domain.subscription.entity.SubscriptionInvoice;
import com.hrm.saas.domain.subscription.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriptionInvoiceRepository extends JpaRepository<SubscriptionInvoice, UUID> {

    Optional<SubscriptionInvoice> findByInvoiceNumber(String invoiceNumber);

    List<SubscriptionInvoice> findByTenantIdOrderByDueDateDesc(UUID tenantId);

    List<SubscriptionInvoice> findBySubscriptionIdOrderByDueDateDesc(UUID subscriptionId);

    List<SubscriptionInvoice> findByStatus(InvoiceStatus status);
}
