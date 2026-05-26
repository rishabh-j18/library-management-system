package com.tcs.lms.usermanagement.repository;

import com.tcs.lms.usermanagement.entity.User;
import com.tcs.lms.usermanagement.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for {@link User}.
 *
 * <p>Because {@code User} carries {@code @SQLRestriction("deleted_at IS NULL")},
 * every method here automatically excludes soft-deleted users &mdash; including
 * {@code findById}, {@code findAll}, and the derived queries below. This is
 * exactly the behaviour the spec wants (deleted users hidden from all listings,
 * spec USR-02/USR-03/D-12).</p>
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Case-sensitive email lookup (non-deleted only). */
    Optional<User> findByEmail(String email);

    /** True if a non-deleted user already uses this email (uniqueness check). */
    boolean existsByEmail(String email);

    /** Paginated filter by status (non-deleted only). */
    Page<User> findByStatus(UserStatus status, Pageable pageable);
}
