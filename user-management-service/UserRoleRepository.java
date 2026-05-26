package com.tcs.lms.usermanagement.repository;

import com.tcs.lms.usermanagement.entity.StaffRole;
import com.tcs.lms.usermanagement.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * Repository for {@link UserRole} (the {@code user_roles} junction table).
 *
 * <p>Roles are managed independently of the soft-delete restriction on
 * {@code User}; cleanup of a deleted user's roles is handled explicitly in the
 * service layer when needed.</p>
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserId(Long userId);

    boolean existsByUserIdAndRole(Long userId, StaffRole role);

    long countByUserId(Long userId);

    void deleteByUserIdAndRole(Long userId, StaffRole role);

    void deleteByUserId(Long userId);

    /** User ids holding a given role (used for the ?role= filter on USR-02). */
    @Query("SELECT ur.userId FROM UserRole ur WHERE ur.role = :role")
    Set<Long> findUserIdsByRole(@Param("role") StaffRole role);

    /** All role assignments for a batch of users (for efficient enrichment). */
    @Query("SELECT ur FROM UserRole ur WHERE ur.userId IN :userIds")
    List<UserRole> findByUserIdIn(@Param("userIds") List<Long> userIds);
}
