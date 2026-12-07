package com.hrm.saas.domain.employee.mapper;

import com.hrm.saas.domain.employee.dto.request.*;
import com.hrm.saas.domain.employee.dto.response.*;
import com.hrm.saas.domain.employee.entity.*;
import com.hrm.saas.domain.employee.enums.AddressType;
import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.organization.entity.*;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import com.hrm.saas.domain.tenant.entity.Tenant;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployeeMapper {

    public Employee toEmployeeEntity(
            Tenant tenant,
            CreateEmployeeRequest req,
            String normalizedCode,
            String normalizedEmail,
            Branch branch,
            WorkLocation location,
            Department department,
            Designation designation,
            JobPosition jobPosition,
            Employee reportingManager) {
        return Employee.builder()
                .tenant(tenant)
                .employeeCode(normalizedCode)
                .firstName(req.getFirstName().trim())
                .middleName(req.getMiddleName() != null ? req.getMiddleName().trim() : null)
                .lastName(req.getLastName().trim())
                .workEmail(normalizedEmail)
                .workPhone(req.getWorkPhone())
                .status(req.getStatus() != null ? req.getStatus() : EmployeeStatus.ACTIVE)
                .employmentType(req.getEmploymentType() != null ? req.getEmploymentType() : EmploymentType.FULL_TIME)
                .hireDate(req.getHireDate())
                .probationEndDate(req.getProbationEndDate())
                .branch(branch)
                .workLocation(location)
                .department(department)
                .designation(designation)
                .jobPosition(jobPosition)
                .reportingManager(reportingManager)
                .build();
    }

    public void updateEmployeeFromRequest(
            Employee emp,
            UpdateEmployeeRequest req,
            String normalizedEmail,
            Branch branch,
            WorkLocation location,
            Department department,
            Designation designation,
            JobPosition jobPosition,
            Employee reportingManager) {
        emp.setFirstName(req.getFirstName().trim());
        emp.setMiddleName(req.getMiddleName() != null ? req.getMiddleName().trim() : null);
        emp.setLastName(req.getLastName().trim());
        emp.setWorkEmail(normalizedEmail);
        emp.setWorkPhone(req.getWorkPhone());
        if (req.getEmploymentType() != null) emp.setEmploymentType(req.getEmploymentType());
        emp.setProbationEndDate(req.getProbationEndDate());
        emp.setConfirmationDate(req.getConfirmationDate());
        emp.setBranch(branch);
        emp.setWorkLocation(location);
        emp.setDepartment(department);
        emp.setDesignation(designation);
        emp.setJobPosition(jobPosition);
        emp.setReportingManager(reportingManager);
    }

    public EmployeeSummaryResponse toSummaryResponse(Employee e, String avatarUrl) {
        return EmployeeSummaryResponse.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .employeeCode(e.getEmployeeCode())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .fullName(e.getFullName())
                .workEmail(e.getWorkEmail())
                .workPhone(e.getWorkPhone())
                .status(e.getStatus())
                .employmentType(e.getEmploymentType())
                .hireDate(e.getHireDate())
                .branchId(e.getBranch() != null ? e.getBranch().getId() : null)
                .branchName(e.getBranch() != null ? e.getBranch().getName() : null)
                .departmentId(e.getDepartment() != null ? e.getDepartment().getId() : null)
                .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
                .designationId(e.getDesignation() != null ? e.getDesignation().getId() : null)
                .designationTitle(e.getDesignation() != null ? e.getDesignation().getTitle() : null)
                .jobPositionId(e.getJobPosition() != null ? e.getJobPosition().getId() : null)
                .jobPositionTitle(e.getJobPosition() != null ? e.getJobPosition().getTitle() : null)
                .avatarUrl(avatarUrl)
                .createdAt(e.getCreatedAt())
                .build();
    }

    public EmployeeProfileResponse toProfileResponse(EmployeeProfile p) {
        if (p == null) return null;
        return EmployeeProfileResponse.builder()
                .id(p.getId())
                .dateOfBirth(p.getDateOfBirth())
                .gender(p.getGender())
                .maritalStatus(p.getMaritalStatus())
                .nationality(p.getNationality())
                .bloodGroup(p.getBloodGroup())
                .nationalIdNumber(p.getNationalIdNumber())
                .passportNumber(p.getPassportNumber())
                .taxIdNumber(p.getTaxIdNumber())
                .avatarUrl(p.getAvatarUrl())
                .avatarS3Key(p.getAvatarS3Key())
                .bio(p.getBio())
                .build();
    }

    public void updateProfileFromRequest(EmployeeProfile p, EmployeeProfileRequest req) {
        p.setDateOfBirth(req.getDateOfBirth());
        p.setGender(req.getGender());
        p.setMaritalStatus(req.getMaritalStatus());
        p.setNationality(req.getNationality());
        p.setBloodGroup(req.getBloodGroup());
        p.setNationalIdNumber(req.getNationalIdNumber());
        p.setPassportNumber(req.getPassportNumber());
        p.setTaxIdNumber(req.getTaxIdNumber());
        if (req.getAvatarUrl() != null) p.setAvatarUrl(req.getAvatarUrl());
        if (req.getAvatarS3Key() != null) p.setAvatarS3Key(req.getAvatarS3Key());
        p.setBio(req.getBio());
    }

    public EmployeeAddress toAddressEntity(Tenant tenant, Employee emp, EmployeeAddressRequest req) {
        return EmployeeAddress.builder()
                .tenant(tenant)
                .employee(emp)
                .addressType(req.getAddressType() != null ? req.getAddressType() : AddressType.PRESENT)
                .addressLine1(req.getAddressLine1().trim())
                .addressLine2(req.getAddressLine2())
                .city(req.getCity().trim())
                .state(req.getState())
                .country(req.getCountry().trim())
                .postalCode(req.getPostalCode())
                .isPrimary(Boolean.TRUE.equals(req.getIsPrimary()))
                .build();
    }

    public EmployeeAddressResponse toAddressResponse(EmployeeAddress a) {
        return EmployeeAddressResponse.builder()
                .id(a.getId())
                .addressType(a.getAddressType())
                .addressLine1(a.getAddressLine1())
                .addressLine2(a.getAddressLine2())
                .city(a.getCity())
                .state(a.getState())
                .country(a.getCountry())
                .postalCode(a.getPostalCode())
                .isPrimary(a.getIsPrimary())
                .build();
    }

    public EmployeeContact toContactEntity(Tenant tenant, Employee emp, EmployeeContactRequest req) {
        return EmployeeContact.builder()
                .tenant(tenant)
                .employee(emp)
                .contactType(req.getContactType())
                .contactValue(req.getContactValue().trim())
                .isPrimary(Boolean.TRUE.equals(req.getIsPrimary()))
                .build();
    }

    public EmployeeContactResponse toContactResponse(EmployeeContact c) {
        return EmployeeContactResponse.builder()
                .id(c.getId())
                .contactType(c.getContactType())
                .contactValue(c.getContactValue())
                .isPrimary(c.getIsPrimary())
                .build();
    }

    public EmployeeEmergencyContact toEmergencyContactEntity(Tenant tenant, Employee emp, EmployeeEmergencyContactRequest req) {
        return EmployeeEmergencyContact.builder()
                .tenant(tenant)
                .employee(emp)
                .name(req.getName().trim())
                .relationship(req.getRelationship().trim())
                .phone(req.getPhone().trim())
                .alternatePhone(req.getAlternatePhone())
                .email(req.getEmail())
                .address(req.getAddress())
                .isPrimary(Boolean.TRUE.equals(req.getIsPrimary()))
                .build();
    }

    public EmployeeEmergencyContactResponse toEmergencyContactResponse(EmployeeEmergencyContact ec) {
        return EmployeeEmergencyContactResponse.builder()
                .id(ec.getId())
                .name(ec.getName())
                .relationship(ec.getRelationship())
                .phone(ec.getPhone())
                .alternatePhone(ec.getAlternatePhone())
                .email(ec.getEmail())
                .address(ec.getAddress())
                .isPrimary(ec.getIsPrimary())
                .build();
    }

    public EmployeeEducation toEducationEntity(Tenant tenant, Employee emp, EmployeeEducationRequest req) {
        return EmployeeEducation.builder()
                .tenant(tenant)
                .employee(emp)
                .institutionName(req.getInstitutionName().trim())
                .degree(req.getDegree().trim())
                .fieldOfStudy(req.getFieldOfStudy())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .gradeOrGpa(req.getGradeOrGpa())
                .isHighest(Boolean.TRUE.equals(req.getIsHighest()))
                .build();
    }

    public EmployeeEducationResponse toEducationResponse(EmployeeEducation ed) {
        return EmployeeEducationResponse.builder()
                .id(ed.getId())
                .institutionName(ed.getInstitutionName())
                .degree(ed.getDegree())
                .fieldOfStudy(ed.getFieldOfStudy())
                .startDate(ed.getStartDate())
                .endDate(ed.getEndDate())
                .gradeOrGpa(ed.getGradeOrGpa())
                .isHighest(ed.getIsHighest())
                .build();
    }

    public EmployeeExperience toExperienceEntity(Tenant tenant, Employee emp, EmployeeExperienceRequest req) {
        return EmployeeExperience.builder()
                .tenant(tenant)
                .employee(emp)
                .companyName(req.getCompanyName().trim())
                .jobTitle(req.getJobTitle().trim())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .isCurrent(Boolean.TRUE.equals(req.getIsCurrent()))
                .description(req.getDescription())
                .build();
    }

    public EmployeeExperienceResponse toExperienceResponse(EmployeeExperience ex) {
        return EmployeeExperienceResponse.builder()
                .id(ex.getId())
                .companyName(ex.getCompanyName())
                .jobTitle(ex.getJobTitle())
                .startDate(ex.getStartDate())
                .endDate(ex.getEndDate())
                .isCurrent(ex.getIsCurrent())
                .description(ex.getDescription())
                .build();
    }

    public EmployeeBankAccount toBankAccountEntity(Tenant tenant, Employee emp, EmployeeBankAccountRequest req) {
        return EmployeeBankAccount.builder()
                .tenant(tenant)
                .employee(emp)
                .bankName(req.getBankName().trim())
                .branchName(req.getBranchName())
                .accountHolderName(req.getAccountHolderName().trim())
                .accountNumber(req.getAccountNumber().trim())
                .routingNumber(req.getRoutingNumber())
                .swiftCode(req.getSwiftCode())
                .currency(req.getCurrency() != null ? req.getCurrency() : "USD")
                .isPrimary(req.getIsPrimary() != null ? req.getIsPrimary() : true)
                .build();
    }

    public EmployeeBankAccountResponse toBankAccountResponse(EmployeeBankAccount ba, boolean includeSensitive) {
        String accNum = ba.getAccountNumber();
        if (!includeSensitive && accNum != null && accNum.length() > 4) {
            accNum = "****" + accNum.substring(accNum.length() - 4);
        }
        return EmployeeBankAccountResponse.builder()
                .id(ba.getId())
                .bankName(ba.getBankName())
                .branchName(ba.getBranchName())
                .accountHolderName(ba.getAccountHolderName())
                .accountNumber(accNum)
                .routingNumber(includeSensitive ? ba.getRoutingNumber() : null)
                .swiftCode(ba.getSwiftCode())
                .currency(ba.getCurrency())
                .isPrimary(ba.getIsPrimary())
                .build();
    }

    public EmployeeDocument toDocumentEntity(Tenant tenant, Employee emp, EmployeeDocumentRequest req) {
        return EmployeeDocument.builder()
                .tenant(tenant)
                .employee(emp)
                .documentType(req.getDocumentType())
                .title(req.getTitle().trim())
                .fileName(req.getFileName().trim())
                .s3Key(req.getS3Key().trim())
                .fileUrl(req.getFileUrl())
                .mimeType(req.getMimeType())
                .fileSizeBytes(req.getFileSizeBytes())
                .issuedDate(req.getIssuedDate())
                .expiryDate(req.getExpiryDate())
                .isVerified(false)
                .build();
    }

    public EmployeeDocumentResponse toDocumentResponse(EmployeeDocument doc) {
        return EmployeeDocumentResponse.builder()
                .id(doc.getId())
                .documentType(doc.getDocumentType())
                .title(doc.getTitle())
                .fileName(doc.getFileName())
                .s3Key(doc.getS3Key())
                .fileUrl(doc.getFileUrl())
                .mimeType(doc.getMimeType())
                .fileSizeBytes(doc.getFileSizeBytes())
                .issuedDate(doc.getIssuedDate())
                .expiryDate(doc.getExpiryDate())
                .isVerified(doc.getIsVerified())
                .createdAt(doc.getCreatedAt())
                .build();
    }

    public EmployeeHistoryResponse toHistoryResponse(
            List<EmployeeStatusHistory> statusHistories,
            List<EmployeeEmploymentHistory> employmentHistories) {
        return EmployeeHistoryResponse.builder()
                .statusHistories(statusHistories.stream().map(s -> EmployeeHistoryResponse.StatusHistoryItem.builder()
                        .id(s.getId())
                        .previousStatus(s.getPreviousStatus())
                        .newStatus(s.getNewStatus())
                        .effectiveDate(s.getEffectiveDate())
                        .reason(s.getReason())
                        .createdAt(s.getCreatedAt())
                        .build()).collect(Collectors.toList()))
                .employmentHistories(employmentHistories.stream().map(e -> EmployeeHistoryResponse.EmploymentHistoryItem.builder()
                        .id(e.getId())
                        .eventType(e.getEventType())
                        .departmentName(e.getDepartmentName())
                        .designationTitle(e.getDesignationTitle())
                        .branchName(e.getBranchName())
                        .effectiveDate(e.getEffectiveDate())
                        .notes(e.getNotes())
                        .createdAt(e.getCreatedAt())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
