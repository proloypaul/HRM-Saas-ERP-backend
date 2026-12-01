package com.hrm.saas.domain.platform.repository;

import com.hrm.saas.domain.platform.entity.PlatformAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlatformAdminRepository extends JpaRepository<PlatformAdmin, UUID> {

    @Query("SELECT pa FROM PlatformAdmin pa JOIN FETCH pa.user u LEFT JOIN FETCH pa.roles r WHERE u.id = :userId")
    Optional<PlatformAdmin> findByUserIdWithRoles(@Param("userId") UUID userId);

    @Query("SELECT pa FROM PlatformAdmin pa JOIN FETCH pa.user u LEFT JOIN FETCH pa.roles r WHERE LOWER(u.email) = LOWER(:email)")
    Optional<PlatformAdmin> findByUserEmailWithRoles(@Param("email") String email);

    boolean existsByUserId(UUID userId);

    @Query("SELECT pa FROM PlatformAdmin pa JOIN FETCH pa.user u LEFT JOIN FETCH pa.roles r ORDER BY pa.createdAt DESC")
    List<PlatformAdmin> findAllWithUserAndRoles();
}
