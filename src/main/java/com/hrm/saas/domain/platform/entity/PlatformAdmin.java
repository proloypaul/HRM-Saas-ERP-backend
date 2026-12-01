package com.hrm.saas.domain.platform.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.auth.entity.User;
import com.hrm.saas.domain.platform.enums.PlatformAdminStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
        name = "platform_admins",
        indexes = {
                @Index(name = "idx_platform_admins_user", columnList = "user_id", unique = true),
                @Index(name = "idx_platform_admins_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformAdmin extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private PlatformAdminStatus status = PlatformAdminStatus.ACTIVE;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "platform_admin_roles",
            joinColumns = @JoinColumn(name = "platform_admin_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"),
            uniqueConstraints = @UniqueConstraint(name = "uq_platform_admin_role", columnNames = {"platform_admin_id", "role_id"})
    )
    @Builder.Default
    private Set<PlatformRole> roles = new HashSet<>();

    public boolean isActive() {
        return PlatformAdminStatus.ACTIVE.equals(this.status);
    }
}
