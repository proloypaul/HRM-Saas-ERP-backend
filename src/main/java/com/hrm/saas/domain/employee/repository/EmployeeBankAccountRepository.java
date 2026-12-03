package com.hrm.saas.domain.employee.repository;

import com.hrm.saas.domain.employee.entity.EmployeeBankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeBankAccountRepository extends JpaRepository<EmployeeBankAccount, UUID> {
    List<EmployeeBankAccount> findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(UUID employeeId, UUID tenantId);
    Optional<EmployeeBankAccount> findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(UUID id, UUID employeeId, UUID tenantId);
}
