package com.hrm.saas.domain.employee.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.auth.entity.AuthActionToken;
import com.hrm.saas.domain.auth.entity.TenantMembership;
import com.hrm.saas.domain.auth.entity.User;
import com.hrm.saas.domain.auth.enums.ActionTokenType;
import com.hrm.saas.domain.auth.enums.MembershipStatus;
import com.hrm.saas.domain.auth.repository.AuthActionTokenRepository;
import com.hrm.saas.domain.auth.repository.TenantMembershipRepository;
import com.hrm.saas.domain.auth.repository.UserRepository;
import com.hrm.saas.domain.auth.security.TokenHashUtils;
import com.hrm.saas.domain.employee.dto.request.*;
import com.hrm.saas.domain.employee.dto.response.*;
import com.hrm.saas.domain.employee.entity.*;
import com.hrm.saas.domain.employee.enums.EmployeeStatus;
import com.hrm.saas.domain.employee.enums.EmploymentEventType;
import com.hrm.saas.domain.employee.mapper.EmployeeMapper;
import com.hrm.saas.domain.employee.repository.*;
import com.hrm.saas.common.mail.EmailService;
import com.hrm.saas.common.storage.S3StorageService;
import com.hrm.saas.domain.employee.service.EmployeeService;
import com.hrm.saas.domain.organization.entity.*;
import com.hrm.saas.domain.organization.enums.EmploymentType;
import com.hrm.saas.domain.organization.repository.*;
import com.hrm.saas.domain.rbac.constants.RbacPermissions;
import com.hrm.saas.domain.rbac.entity.Role;
import com.hrm.saas.domain.rbac.repository.RoleRepository;
import com.hrm.saas.domain.subscription.constant.FeatureCodes;
import com.hrm.saas.domain.subscription.service.EntitlementService;
import com.hrm.saas.domain.subscription.service.UsageTrackingService;
import com.hrm.saas.domain.tenant.entity.Tenant;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final List<EmployeeStatus> ACTIVE_HEADCOUNT_STATUSES = List.of(
            EmployeeStatus.PROBATION, EmployeeStatus.ACTIVE, EmployeeStatus.ON_LEAVE);

    private final EmployeeRepository employeeRepository;
    private final EmployeeProfileRepository profileRepository;
    private final EmployeeAddressRepository addressRepository;
    private final EmployeeContactRepository contactRepository;
    private final EmployeeEmergencyContactRepository emergencyContactRepository;
    private final EmployeeEducationRepository educationRepository;
    private final EmployeeExperienceRepository experienceRepository;
    private final EmployeeBankAccountRepository bankAccountRepository;
    private final EmployeeDocumentRepository documentRepository;
    private final EmployeeStatusHistoryRepository statusHistoryRepository;
    private final EmployeeEmploymentHistoryRepository employmentHistoryRepository;

    private final TenantRepository tenantRepository;
    private final BranchRepository branchRepository;
    private final WorkLocationRepository workLocationRepository;
    private final DepartmentRepository departmentRepository;
    private final DesignationRepository designationRepository;
    private final JobPositionRepository jobPositionRepository;

    private final UserRepository userRepository;
    private final TenantMembershipRepository membershipRepository;
    private final RoleRepository roleRepository;
    private final AuthActionTokenRepository actionTokenRepository;
    private final PasswordEncoder passwordEncoder;

    private final EmployeeMapper employeeMapper;
    private final EntitlementService entitlementService;
    private final UsageTrackingService usageTrackingService;
    private final S3StorageService s3StorageService;
    private final EmailService emailService;

    @Value("${app.invitation.expiration-hours:72}")
    private long invitationExpirationHours;

    @Value("${app.invitation.frontend-protocol:http}")
    private String frontendProtocol;

    @Value("${app.invitation.frontend-port:3000}")
    private String frontendPort;

    @Value("${app.tenancy.base-domain:localhost}")
    private String baseDomain;

    private Tenant getTenantOrThrow(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new AppException("Tenant workspace not found", HttpStatus.NOT_FOUND));
    }

    private Employee getEmployeeOrThrow(UUID tenantId, UUID employeeId) {
        return employeeRepository.findByIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId)
                .orElseThrow(() -> new AppException("Employee not found", HttpStatus.NOT_FOUND));
    }

    private void syncEmployeeUsage(UUID tenantId) {
        long count = employeeRepository.countByTenantIdAndStatusInAndIsDeletedFalse(tenantId, ACTIVE_HEADCOUNT_STATUSES);
        usageTrackingService.recordUsage(tenantId, FeatureCodes.MAX_EMPLOYEES, count);
    }

    // ─────────────────────────────────────────────────────────────
    // 1-4. Core Employee CRUD & Search
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public EmployeeSummaryResponse createEmployee(UUID tenantId, CreateEmployeeRequest req, UUID actorUserId) {
        entitlementService.validateLimit(tenantId, FeatureCodes.MAX_EMPLOYEES, 1L);

        String code = req.getEmployeeCode().trim().toUpperCase();
        String email = req.getWorkEmail().trim().toLowerCase();

        if (employeeRepository.existsByTenantIdAndEmployeeCodeIgnoreCaseAndIsDeletedFalse(tenantId, code)) {
            throw new AppException("Employee with code '" + code + "' already exists", HttpStatus.CONFLICT);
        }
        if (employeeRepository.existsByTenantIdAndWorkEmailIgnoreCaseAndIsDeletedFalse(tenantId, email)) {
            throw new AppException("Employee with work email '" + email + "' already exists", HttpStatus.CONFLICT);
        }

        Tenant tenant = getTenantOrThrow(tenantId);
        Branch branch = req.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        WorkLocation location = req.getWorkLocationId() != null
                ? workLocationRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getWorkLocationId(), tenantId)
                        .orElseThrow(() -> new AppException("Work location not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        Department dept = req.getDepartmentId() != null
                ? departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getDepartmentId(), tenantId)
                        .orElseThrow(() -> new AppException("Department not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        Designation des = req.getDesignationId() != null
                ? designationRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getDesignationId(), tenantId)
                        .orElseThrow(() -> new AppException("Designation not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        JobPosition pos = req.getJobPositionId() != null
                ? jobPositionRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getJobPositionId(), tenantId)
                        .orElseThrow(() -> new AppException("Job position not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        Employee manager = req.getReportingManagerId() != null
                ? getEmployeeOrThrow(tenantId, req.getReportingManagerId())
                : null;

        Employee saved = employeeRepository.save(employeeMapper.toEmployeeEntity(
                tenant, req, code, email, branch, location, dept, des, pos, manager));

        // Create empty 1:1 profile
        profileRepository.save(EmployeeProfile.builder().tenant(tenant).employee(saved).build());

        // Record initial status & employment history
        statusHistoryRepository.save(EmployeeStatusHistory.builder()
                .tenant(tenant)
                .employee(saved)
                .previousStatus(null)
                .newStatus(saved.getStatus())
                .effectiveDate(saved.getHireDate())
                .reason("Initial hire")
                .changedByUserId(actorUserId)
                .build());

        employmentHistoryRepository.save(EmployeeEmploymentHistory.builder()
                .tenant(tenant)
                .employee(saved)
                .eventType(EmploymentEventType.HIRED)
                .departmentName(dept != null ? dept.getName() : null)
                .designationTitle(des != null ? des.getTitle() : null)
                .branchName(branch != null ? branch.getName() : null)
                .effectiveDate(saved.getHireDate())
                .notes("Employee onboarded")
                .recordedByUserId(actorUserId)
                .build());

        syncEmployeeUsage(tenantId);
        return employeeMapper.toSummaryResponse(saved, null);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeSummaryResponse> listEmployees(
            UUID tenantId, String search, UUID departmentId, UUID branchId,
            UUID designationId, EmployeeStatus status, EmploymentType employmentType, Pageable pageable) {

        Specification<Employee> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("tenant").get("id"), tenantId));
            predicates.add(cb.isFalse(root.get("isDeleted")));

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")), pattern),
                        cb.like(cb.lower(root.get("employeeCode")), pattern),
                        cb.like(cb.lower(root.get("workEmail")), pattern)
                ));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }
            if (branchId != null) {
                predicates.add(cb.equal(root.get("branch").get("id"), branchId));
            }
            if (designationId != null) {
                predicates.add(cb.equal(root.get("designation").get("id"), designationId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (employmentType != null) {
                predicates.add(cb.equal(root.get("employmentType"), employmentType));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return employeeRepository.findAll(spec, pageable)
                .map(e -> employeeMapper.toSummaryResponse(e, null));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDetailResponse getEmployeeDetails(UUID tenantId, UUID employeeId, boolean includeSensitive) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        EmployeeProfile profile = profileRepository.findByEmployeeIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId).orElse(null);

        EmployeeProfileResponse profileResp = employeeMapper.toProfileResponse(profile);
        if (profileResp != null && profileResp.getAvatarS3Key() != null) {
            profileResp.setAvatarUrl(s3StorageService.generatePresignedDownloadUrl(profileResp.getAvatarS3Key()));
        }

        return EmployeeDetailResponse.builder()
                .id(emp.getId())
                .userId(emp.getUserId())
                .employeeCode(emp.getEmployeeCode())
                .firstName(emp.getFirstName())
                .middleName(emp.getMiddleName())
                .lastName(emp.getLastName())
                .fullName(emp.getFullName())
                .workEmail(emp.getWorkEmail())
                .workPhone(emp.getWorkPhone())
                .status(emp.getStatus())
                .employmentType(emp.getEmploymentType())
                .hireDate(emp.getHireDate())
                .probationEndDate(emp.getProbationEndDate())
                .confirmationDate(emp.getConfirmationDate())
                .terminationDate(emp.getTerminationDate())
                .terminationReason(emp.getTerminationReason())
                .branchId(emp.getBranch() != null ? emp.getBranch().getId() : null)
                .branchName(emp.getBranch() != null ? emp.getBranch().getName() : null)
                .workLocationId(emp.getWorkLocation() != null ? emp.getWorkLocation().getId() : null)
                .workLocationName(emp.getWorkLocation() != null ? emp.getWorkLocation().getName() : null)
                .departmentId(emp.getDepartment() != null ? emp.getDepartment().getId() : null)
                .departmentName(emp.getDepartment() != null ? emp.getDepartment().getName() : null)
                .designationId(emp.getDesignation() != null ? emp.getDesignation().getId() : null)
                .designationTitle(emp.getDesignation() != null ? emp.getDesignation().getTitle() : null)
                .jobPositionId(emp.getJobPosition() != null ? emp.getJobPosition().getId() : null)
                .jobPositionTitle(emp.getJobPosition() != null ? emp.getJobPosition().getTitle() : null)
                .reportingManagerId(emp.getReportingManager() != null ? emp.getReportingManager().getId() : null)
                .reportingManagerName(emp.getReportingManager() != null ? emp.getReportingManager().getFullName() : null)
                .profile(profileResp)
                .addresses(listAddresses(tenantId, employeeId))
                .contacts(listContacts(tenantId, employeeId))
                .emergencyContacts(listEmergencyContacts(tenantId, employeeId))
                .educations(listEducations(tenantId, employeeId))
                .experiences(listExperiences(tenantId, employeeId))
                .bankAccounts(listBankAccounts(tenantId, employeeId, includeSensitive))
                .documents(listDocuments(tenantId, employeeId))
                .createdAt(emp.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public EmployeeSummaryResponse updateEmployee(UUID tenantId, UUID employeeId, UpdateEmployeeRequest req, UUID actorUserId) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        String email = req.getWorkEmail().trim().toLowerCase();

        if (!emp.getWorkEmail().equalsIgnoreCase(email) &&
                employeeRepository.existsByTenantIdAndWorkEmailIgnoreCaseAndIsDeletedFalse(tenantId, email)) {
            throw new AppException("Employee with work email '" + email + "' already exists", HttpStatus.CONFLICT);
        }

        Branch branch = req.getBranchId() != null
                ? branchRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getBranchId(), tenantId)
                        .orElseThrow(() -> new AppException("Branch not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        WorkLocation location = req.getWorkLocationId() != null
                ? workLocationRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getWorkLocationId(), tenantId)
                        .orElseThrow(() -> new AppException("Work location not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        Department dept = req.getDepartmentId() != null
                ? departmentRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getDepartmentId(), tenantId)
                        .orElseThrow(() -> new AppException("Department not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        Designation des = req.getDesignationId() != null
                ? designationRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getDesignationId(), tenantId)
                        .orElseThrow(() -> new AppException("Designation not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        JobPosition pos = req.getJobPositionId() != null
                ? jobPositionRepository.findByIdAndTenantIdAndIsDeletedFalse(req.getJobPositionId(), tenantId)
                        .orElseThrow(() -> new AppException("Job position not found in this workspace", HttpStatus.BAD_REQUEST))
                : null;
        Employee manager = req.getReportingManagerId() != null
                ? getEmployeeOrThrow(tenantId, req.getReportingManagerId())
                : null;

        employeeMapper.updateEmployeeFromRequest(emp, req, email, branch, location, dept, des, pos, manager);
        Employee saved = employeeRepository.save(emp);
        return employeeMapper.toSummaryResponse(saved, null);
    }

    @Override
    @Transactional
    public void deleteEmployee(UUID tenantId, UUID employeeId) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);

        // Clean up S3 files (avatar + documents)
        profileRepository.findByEmployeeIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId)
                .ifPresent(p -> {
                    if (p.getAvatarS3Key() != null) {
                        s3StorageService.deleteObject(p.getAvatarS3Key());
                    }
                    p.setIsDeleted(true);
                    p.setDeletedAt(Instant.now());
                    profileRepository.save(p);
                });

        List<EmployeeDocument> docs = documentRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByCreatedAtDesc(employeeId, tenantId);
        for (EmployeeDocument doc : docs) {
            s3StorageService.deleteObject(doc.getS3Key());
            doc.setIsDeleted(true);
            doc.setDeletedAt(Instant.now());
            documentRepository.save(doc);
        }

        emp.setIsDeleted(true);
        emp.setDeletedAt(Instant.now());
        employeeRepository.save(emp);
        syncEmployeeUsage(tenantId);
    }

    // ─────────────────────────────────────────────────────────────
    // 5. Profile
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public EmployeeProfileResponse updateProfile(UUID tenantId, UUID employeeId, EmployeeProfileRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        EmployeeProfile profile = profileRepository.findByEmployeeIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId)
                .orElseGet(() -> EmployeeProfile.builder().tenant(emp.getTenant()).employee(emp).build());

        // Delete old avatar from S3 if replaced
        if (request.getAvatarS3Key() != null && profile.getAvatarS3Key() != null
                && !request.getAvatarS3Key().equals(profile.getAvatarS3Key())) {
            s3StorageService.deleteObject(profile.getAvatarS3Key());
        }

        employeeMapper.updateProfileFromRequest(profile, request);
        EmployeeProfile saved = profileRepository.save(profile);
        return employeeMapper.toProfileResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────
    // 6-10. Sub-Resources
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeAddressResponse> listAddresses(UUID tenantId, UUID employeeId) {
        getEmployeeOrThrow(tenantId, employeeId);
        return addressRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId)
                .stream().map(employeeMapper::toAddressResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeAddressResponse addAddress(UUID tenantId, UUID employeeId, EmployeeAddressRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        return employeeMapper.toAddressResponse(addressRepository.save(employeeMapper.toAddressEntity(emp.getTenant(), emp, request)));
    }

    @Override
    @Transactional
    public void deleteAddress(UUID tenantId, UUID employeeId, UUID addressId) {
        EmployeeAddress addr = addressRepository.findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(addressId, employeeId, tenantId)
                .orElseThrow(() -> new AppException("Address not found", HttpStatus.NOT_FOUND));
        addr.setIsDeleted(true);
        addr.setDeletedAt(Instant.now());
        addressRepository.save(addr);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeContactResponse> listContacts(UUID tenantId, UUID employeeId) {
        getEmployeeOrThrow(tenantId, employeeId);
        return contactRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId)
                .stream().map(employeeMapper::toContactResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeContactResponse addContact(UUID tenantId, UUID employeeId, EmployeeContactRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        return employeeMapper.toContactResponse(contactRepository.save(employeeMapper.toContactEntity(emp.getTenant(), emp, request)));
    }

    @Override
    @Transactional
    public void deleteContact(UUID tenantId, UUID employeeId, UUID contactId) {
        EmployeeContact c = contactRepository.findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(contactId, employeeId, tenantId)
                .orElseThrow(() -> new AppException("Contact not found", HttpStatus.NOT_FOUND));
        c.setIsDeleted(true);
        c.setDeletedAt(Instant.now());
        contactRepository.save(c);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeEducationResponse> listEducations(UUID tenantId, UUID employeeId) {
        getEmployeeOrThrow(tenantId, employeeId);
        return educationRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByEndDateDesc(employeeId, tenantId)
                .stream().map(employeeMapper::toEducationResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeEducationResponse addEducation(UUID tenantId, UUID employeeId, EmployeeEducationRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        return employeeMapper.toEducationResponse(educationRepository.save(employeeMapper.toEducationEntity(emp.getTenant(), emp, request)));
    }

    @Override
    @Transactional
    public void deleteEducation(UUID tenantId, UUID employeeId, UUID educationId) {
        EmployeeEducation ed = educationRepository.findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(educationId, employeeId, tenantId)
                .orElseThrow(() -> new AppException("Education record not found", HttpStatus.NOT_FOUND));
        ed.setIsDeleted(true);
        ed.setDeletedAt(Instant.now());
        educationRepository.save(ed);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeExperienceResponse> listExperiences(UUID tenantId, UUID employeeId) {
        getEmployeeOrThrow(tenantId, employeeId);
        return experienceRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByStartDateDesc(employeeId, tenantId)
                .stream().map(employeeMapper::toExperienceResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeExperienceResponse addExperience(UUID tenantId, UUID employeeId, EmployeeExperienceRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        return employeeMapper.toExperienceResponse(experienceRepository.save(employeeMapper.toExperienceEntity(emp.getTenant(), emp, request)));
    }

    @Override
    @Transactional
    public void deleteExperience(UUID tenantId, UUID employeeId, UUID experienceId) {
        EmployeeExperience ex = experienceRepository.findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(experienceId, employeeId, tenantId)
                .orElseThrow(() -> new AppException("Experience record not found", HttpStatus.NOT_FOUND));
        ex.setIsDeleted(true);
        ex.setDeletedAt(Instant.now());
        experienceRepository.save(ex);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeEmergencyContactResponse> listEmergencyContacts(UUID tenantId, UUID employeeId) {
        getEmployeeOrThrow(tenantId, employeeId);
        return emergencyContactRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId)
                .stream().map(employeeMapper::toEmergencyContactResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeEmergencyContactResponse addEmergencyContact(UUID tenantId, UUID employeeId, EmployeeEmergencyContactRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        return employeeMapper.toEmergencyContactResponse(emergencyContactRepository.save(
                employeeMapper.toEmergencyContactEntity(emp.getTenant(), emp, request)));
    }

    @Override
    @Transactional
    public void deleteEmergencyContact(UUID tenantId, UUID employeeId, UUID contactId) {
        EmployeeEmergencyContact ec = emergencyContactRepository.findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(contactId, employeeId, tenantId)
                .orElseThrow(() -> new AppException("Emergency contact not found", HttpStatus.NOT_FOUND));
        ec.setIsDeleted(true);
        ec.setDeletedAt(Instant.now());
        emergencyContactRepository.save(ec);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeBankAccountResponse> listBankAccounts(UUID tenantId, UUID employeeId, boolean includeSensitive) {
        getEmployeeOrThrow(tenantId, employeeId);
        return bankAccountRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalse(employeeId, tenantId)
                .stream().map(ba -> employeeMapper.toBankAccountResponse(ba, includeSensitive)).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeBankAccountResponse addBankAccount(UUID tenantId, UUID employeeId, EmployeeBankAccountRequest request, boolean includeSensitive) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        return employeeMapper.toBankAccountResponse(
                bankAccountRepository.save(employeeMapper.toBankAccountEntity(emp.getTenant(), emp, request)),
                includeSensitive);
    }

    @Override
    @Transactional
    public void deleteBankAccount(UUID tenantId, UUID employeeId, UUID accountId) {
        EmployeeBankAccount ba = bankAccountRepository.findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(accountId, employeeId, tenantId)
                .orElseThrow(() -> new AppException("Bank account not found", HttpStatus.NOT_FOUND));
        ba.setIsDeleted(true);
        ba.setDeletedAt(Instant.now());
        bankAccountRepository.save(ba);
    }

    @Override
    @Transactional(readOnly = true)
    public PresignUploadResponse presignUpload(UUID tenantId, UUID employeeId, PresignUploadRequest request) {
        getEmployeeOrThrow(tenantId, employeeId);
        return s3StorageService.generatePresignedUploadUrl(
                tenantId, "employees", employeeId, request.getCategory(), request.getFileName(), request.getContentType());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDocumentResponse> listDocuments(UUID tenantId, UUID employeeId) {
        getEmployeeOrThrow(tenantId, employeeId);
        return documentRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByCreatedAtDesc(employeeId, tenantId)
                .stream().map(doc -> {
                    EmployeeDocumentResponse resp = employeeMapper.toDocumentResponse(doc);
                    resp.setFileUrl(s3StorageService.generatePresignedDownloadUrl(doc.getS3Key()));
                    return resp;
                }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeDocumentResponse addDocument(UUID tenantId, UUID employeeId, EmployeeDocumentRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        EmployeeDocument saved = documentRepository.save(employeeMapper.toDocumentEntity(emp.getTenant(), emp, request));
        EmployeeDocumentResponse resp = employeeMapper.toDocumentResponse(saved);
        resp.setFileUrl(s3StorageService.generatePresignedDownloadUrl(saved.getS3Key()));
        return resp;
    }

    @Override
    @Transactional
    public void deleteDocument(UUID tenantId, UUID employeeId, UUID documentId) {
        EmployeeDocument doc = documentRepository.findByIdAndEmployeeIdAndTenantIdAndIsDeletedFalse(documentId, employeeId, tenantId)
                .orElseThrow(() -> new AppException("Document not found", HttpStatus.NOT_FOUND));
        s3StorageService.deleteObject(doc.getS3Key());
        doc.setIsDeleted(true);
        doc.setDeletedAt(Instant.now());
        documentRepository.save(doc);
    }

    // ─────────────────────────────────────────────────────────────
    // 11-14. Lifecycle & History
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public EmployeeSummaryResponse changeStatus(UUID tenantId, UUID employeeId, EmployeeLifecycleRequest request, UUID actorUserId) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        if (request.getNewStatus() == null) {
            throw new AppException("New status is required", HttpStatus.BAD_REQUEST);
        }
        EmployeeStatus prev = emp.getStatus();
        emp.setStatus(request.getNewStatus());
        Employee saved = employeeRepository.save(emp);

        statusHistoryRepository.save(EmployeeStatusHistory.builder()
                .tenant(emp.getTenant())
                .employee(saved)
                .previousStatus(prev)
                .newStatus(request.getNewStatus())
                .effectiveDate(request.getEffectiveDate())
                .reason(request.getReason())
                .changedByUserId(actorUserId)
                .build());

        syncEmployeeUsage(tenantId);
        return employeeMapper.toSummaryResponse(saved, null);
    }

    @Override
    @Transactional
    public EmployeeSummaryResponse terminateEmployee(UUID tenantId, UUID employeeId, EmployeeLifecycleRequest request, UUID actorUserId) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        EmployeeStatus prev = emp.getStatus();
        emp.setStatus(EmployeeStatus.TERMINATED);
        emp.setTerminationDate(request.getEffectiveDate());
        emp.setTerminationReason(request.getReason());
        Employee saved = employeeRepository.save(emp);

        statusHistoryRepository.save(EmployeeStatusHistory.builder()
                .tenant(emp.getTenant())
                .employee(saved)
                .previousStatus(prev)
                .newStatus(EmployeeStatus.TERMINATED)
                .effectiveDate(request.getEffectiveDate())
                .reason(request.getReason())
                .changedByUserId(actorUserId)
                .build());

        employmentHistoryRepository.save(EmployeeEmploymentHistory.builder()
                .tenant(emp.getTenant())
                .employee(saved)
                .eventType(EmploymentEventType.TERMINATED)
                .departmentName(emp.getDepartment() != null ? emp.getDepartment().getName() : null)
                .designationTitle(emp.getDesignation() != null ? emp.getDesignation().getTitle() : null)
                .branchName(emp.getBranch() != null ? emp.getBranch().getName() : null)
                .effectiveDate(request.getEffectiveDate())
                .notes(request.getReason())
                .recordedByUserId(actorUserId)
                .build());

        syncEmployeeUsage(tenantId);
        return employeeMapper.toSummaryResponse(saved, null);
    }

    @Override
    @Transactional
    public EmployeeSummaryResponse rejoinEmployee(UUID tenantId, UUID employeeId, EmployeeLifecycleRequest request, UUID actorUserId) {
        entitlementService.validateLimit(tenantId, FeatureCodes.MAX_EMPLOYEES, 1L);
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        EmployeeStatus prev = emp.getStatus();
        emp.setStatus(EmployeeStatus.ACTIVE);
        emp.setTerminationDate(null);
        emp.setTerminationReason(null);
        Employee saved = employeeRepository.save(emp);

        statusHistoryRepository.save(EmployeeStatusHistory.builder()
                .tenant(emp.getTenant())
                .employee(saved)
                .previousStatus(prev)
                .newStatus(EmployeeStatus.ACTIVE)
                .effectiveDate(request.getEffectiveDate())
                .reason(request.getReason() != null ? request.getReason() : "Rejoined")
                .changedByUserId(actorUserId)
                .build());

        employmentHistoryRepository.save(EmployeeEmploymentHistory.builder()
                .tenant(emp.getTenant())
                .employee(saved)
                .eventType(EmploymentEventType.REJOINED)
                .departmentName(emp.getDepartment() != null ? emp.getDepartment().getName() : null)
                .designationTitle(emp.getDesignation() != null ? emp.getDesignation().getTitle() : null)
                .branchName(emp.getBranch() != null ? emp.getBranch().getName() : null)
                .effectiveDate(request.getEffectiveDate())
                .notes(request.getReason())
                .recordedByUserId(actorUserId)
                .build());

        syncEmployeeUsage(tenantId);
        return employeeMapper.toSummaryResponse(saved, null);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeHistoryResponse getHistory(UUID tenantId, UUID employeeId) {
        getEmployeeOrThrow(tenantId, employeeId);
        return employeeMapper.toHistoryResponse(
                statusHistoryRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByEffectiveDateDescCreatedAtDesc(employeeId, tenantId),
                employmentHistoryRepository.findAllByEmployeeIdAndTenantIdAndIsDeletedFalseOrderByEffectiveDateDescCreatedAtDesc(employeeId, tenantId)
        );
    }

    // ─────────────────────────────────────────────────────────────
    // Step 7.3. Invite to ERP
    // ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public InviteEmployeeResponse inviteToErp(UUID tenantId, UUID employeeId, InviteEmployeeRequest request) {
        Employee emp = getEmployeeOrThrow(tenantId, employeeId);
        Tenant tenant = emp.getTenant();
        String email = emp.getWorkEmail().trim().toLowerCase();

        // 1. Find or create User
        User user = userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(email).orElseGet(() -> {
            User newUser = User.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .firstName(emp.getFirstName())
                    .lastName(emp.getLastName())
                    .phone(emp.getWorkPhone())
                    .isEmailVerified(false)
                    .isActive(true)
                    .build();
            return userRepository.save(newUser);
        });

        // 2. Resolve Role in Tenant
        Role role;
        if (request != null && request.getRoleId() != null) {
            role = roleRepository.findById(request.getRoleId())
                    .filter(r -> r.getTenant() != null && r.getTenant().getId().equals(tenantId))
                    .orElseThrow(() -> new AppException("Role not found in this workspace", HttpStatus.BAD_REQUEST));
        } else {
            String roleCode = (request != null && request.getRoleCode() != null && !request.getRoleCode().isBlank())
                    ? request.getRoleCode().trim().toUpperCase()
                    : RbacPermissions.ROLE_EMPLOYEE;
            role = roleRepository.findByTenantIdAndCodeIgnoreCase(tenantId, roleCode)
                    .orElseThrow(() -> new AppException("Role '" + roleCode + "' not found in this workspace", HttpStatus.BAD_REQUEST));
        }

        // 3. Create or update TenantMembership
        TenantMembership membership = membershipRepository.findByUserIdAndTenantId(user.getId(), tenantId)
                .orElseGet(() -> TenantMembership.builder()
                        .user(user)
                        .tenant(tenant)
                        .isOwner(false)
                        .status(MembershipStatus.ACTIVE)
                        .joinedAt(Instant.now())
                        .roles(new HashSet<>())
                        .build());
        membership.getRoles().add(role);
        membershipRepository.save(membership);

        // 4. Link Employee -> User
        emp.setUserId(user.getId());
        employeeRepository.save(emp);

        // 5. Generate invitation token & send tenant-scoped email
        String rawToken = UUID.randomUUID().toString().replace("-", "");
        actionTokenRepository.save(AuthActionToken.builder()
                .user(user)
                .tokenType(ActionTokenType.EMAIL_VERIFICATION)
                .tokenHash(TokenHashUtils.hashToken(rawToken))
                .expiresAt(Instant.now().plusSeconds(invitationExpirationHours * 3600))
                .build());

        String portSuffix = (frontendPort != null && !frontendPort.isBlank()) ? ":" + frontendPort : "";
        String tenantHost = tenant.getSlug() + "." + baseDomain;
        String inviteLink = String.format("%s://%s%s/verify-email?token=%s",
                frontendProtocol, tenantHost, portSuffix, rawToken);
        emailService.sendEmployeeInvitationEmail(email, emp.getFullName(), tenant.getName(), inviteLink);

        return InviteEmployeeResponse.builder()
                .employeeId(emp.getId())
                .userId(user.getId())
                .workEmail(email)
                .assignedRole(role.getCode())
                .invitationStatus("SENT")
                .build();
    }
}
