package com.hrm.saas.domain.employee.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "employee_bank_accounts", indexes = {
                @Index(name = "idx_emp_bank_tenant_emp", columnList = "tenant_id, employee_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeBankAccount extends BaseEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        @Column(name = "id", updatable = false, nullable = false)
        private UUID id;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "tenant_id", nullable = false)
        private Tenant tenant;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "employee_id", nullable = false)
        private Employee employee;

        @Column(name = "bank_name", nullable = false, length = 120)
        private String bankName;

        @Column(name = "branch_name", length = 120)
        private String branchName;

        @Column(name = "account_holder_name", nullable = false, length = 150)
        private String accountHolderName;

        @Column(name = "account_number", nullable = false, length = 80)
        private String accountNumber;

        @Column(name = "routing_number", length = 60)
        private String routingNumber;

        @Column(name = "swift_code", length = 30)
        private String swiftCode;

        @Column(name = "currency", nullable = false, length = 10)
        @Builder.Default
        private String currency = "BDT";

        @Column(name = "is_primary", nullable = false)
        @Builder.Default
        private Boolean isPrimary = true;
}
