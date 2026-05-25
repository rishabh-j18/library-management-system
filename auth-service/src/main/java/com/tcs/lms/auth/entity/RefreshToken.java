package com.tcs.lms.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Refresh token record (spec Section 5.1).
 *
 * <p>A long-lived (7 day) opaque UUID stored server-side so it can be revoked
 * (on logout, password change, or admin action). Exchanging a valid, unexpired,
 * non-revoked refresh token yields a fresh access token (spec AUTH-02).</p>
 */
@Entity
@Table(
        name = "refresh_token",
        indexes = {
                @Index(name = "idx_refresh_token_value", columnList = "token", unique = true),
                @Index(name = "idx_refresh_token_staff", columnList = "staffId")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The staff member this token belongs to (FK conceptually to User Mgmt). */
    @Column(nullable = false)
    private String staffId;

    /** The opaque refresh token value (a UUID string). Unique. */
    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant issuedAt;

    /** Absolute expiry instant (issuedAt + 7 days). */
    @Column(nullable = false)
    private Instant expiresAt;

    /** Revoked tokens are kept for audit but rejected on use. */
    @Column(nullable = false)
    @Builder.Default
    private boolean revoked = false;

    /** Convenience: a token is usable only if not revoked and not expired. */
    public boolean isActive() {
        return !revoked && expiresAt != null && Instant.now().isBefore(expiresAt);
    }
}
