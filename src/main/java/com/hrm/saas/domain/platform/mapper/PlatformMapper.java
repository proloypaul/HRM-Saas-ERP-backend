package com.hrm.saas.domain.platform.mapper;

import com.hrm.saas.domain.auth.entity.User;
import com.hrm.saas.domain.platform.constant.PlatformRoles;
import com.hrm.saas.domain.platform.dto.response.PlatformAdminResponse;
import com.hrm.saas.domain.platform.entity.PlatformAdmin;
import com.hrm.saas.domain.platform.entity.PlatformRole;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PlatformMapper {

    public PlatformAdminResponse toResponse(PlatformAdmin admin) {
        if (admin == null) {
            return null;
        }

        User u = admin.getUser();
        List<String> roleCodes = admin.getRoles() != null
                ? admin.getRoles().stream().map(PlatformRole::getCode).collect(Collectors.toList())
                : List.of();

        Set<String> authorities = new HashSet<>();
        for (String rCode : roleCodes) {
            authorities.addAll(PlatformRoles.getAuthoritiesForRole(rCode));
        }

        return PlatformAdminResponse.builder()
                .adminId(admin.getId())
                .userId(u != null ? u.getId() : null)
                .email(u != null ? u.getEmail() : null)
                .firstName(u != null ? u.getFirstName() : null)
                .lastName(u != null ? u.getLastName() : null)
                .fullName(u != null ? u.getFullName() : null)
                .phone(u != null ? u.getPhone() : null)
                .status(admin.getStatus())
                .roles(roleCodes)
                .authorities(authorities)
                .createdAt(admin.getCreatedAt())
                .build();
    }

    public List<PlatformAdminResponse> toResponseList(List<PlatformAdmin> admins) {
        if (admins == null) {
            return List.of();
        }
        return admins.stream().map(this::toResponse).collect(Collectors.toList());
    }
}
