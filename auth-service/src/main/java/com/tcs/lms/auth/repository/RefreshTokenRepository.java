package com.tcs.lms.auth.repository;

import com.tcs.lms.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /** Look up a refresh token by its opaque value. */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Revoke every active refresh token for a staff member.
     * Used on logout-all, password change (spec AUTH-05) and admin reset.
     *
     * @return number of tokens revoked
     */
    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.staffId = :staffId AND r.revoked = false")
    int revokeAllForStaff(@Param("staffId") String staffId);

    /** Bulk delete tokens that have already expired (scheduled cleanup). */
    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < :now")
    int deleteAllExpired(@Param("now") Instant now);
}
