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
 * Password reset token record (spec Section 5.1, feature AUTH-06).
 *
 * <p>Because the LMS has no email system, an Admin triggers a reset and the
 * generated token is returned in the API response for the Admin to relay
 * manually. The token is single-use and expires in 24 hours.</p>
 */
@Entity
@Table(
        name = "password_reset_token",
        indexes = {
                @Index(name = "idx_reset_token_value", columnList = "resetToken", unique = true),
                @Index(name = "idx_reset_token_staff", columnList = "staffId")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String staffId;

    /** Single-use reset token (a UUID string). Unique. */
    @Column(nullable = false, unique = true, length = 64)
    private String resetToken;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /** Absolute expiry instant (createdAt + 24 hours). */
    @Column(nullable = false)
    private Instant expiresAt;

    /** Once consumed, the token cannot be reused. */
    @Column(nullable = false)
    @Builder.Default
    private boolean used = false;

    /** Usable only if not already used and not expired. */
    public boolean isUsable() {
        return !used && expiresAt != null && Instant.now().isBefore(expiresAt);
    }
}
