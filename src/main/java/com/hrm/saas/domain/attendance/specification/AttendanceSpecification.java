package com.hrm.saas.domain.attendance.specification;

import com.hrm.saas.domain.attendance.entity.AttendanceRecord;
import com.hrm.saas.domain.attendance.enums.AttendanceStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AttendanceSpecification {

    private AttendanceSpecification() {
    }

    public static Specification<AttendanceRecord> filterRecords(
            UUID tenantId,
            LocalDate dateFrom,
            LocalDate dateTo,
            UUID employeeId,
            UUID departmentId,
            UUID branchId,
            AttendanceStatus status) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("tenant").get("id"), tenantId));
            predicates.add(cb.isFalse(root.get("isDeleted")));

            if (dateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("attendanceDate"), dateFrom));
            }
            if (dateTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("attendanceDate"), dateTo));
            }
            if (employeeId != null) {
                predicates.add(cb.equal(root.get("employee").get("id"), employeeId));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("employee").get("department").get("id"), departmentId));
            }
            if (branchId != null) {
                predicates.add(cb.equal(root.get("employee").get("branch").get("id"), branchId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
