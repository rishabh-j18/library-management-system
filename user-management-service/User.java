package com.tcs.lms.usermanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Staff user (spec Section 5.2).
 *
 * <p>Owns profile fields, the bcrypt {@code passwordHash}, and {@link UserStatus}.
 * Roles are stored separately in the {@link UserRole} entity ({@code user_roles}
 * table) keyed by {@code user_id}, matching the spec's data model.</p>
 *
 * <p><strong>Soft delete:</strong> {@link #deletedAt} is set instead of
 * physically removing the row (spec D-02 / D-12). The class-level
 * {@code @SQLRestriction("deleted_at IS NULL")} makes Hibernate automatically
 * exclude soft-deleted rows from <em>all</em> queries (findAll, findById, and
 * derived queries), so callers never see deleted users. The record is preserved
 * for audit-trail referential integrity (IssueRecords / AuditLogs reference
 * staffId).</p>
 *
 * <p>Note: {@code @SQLRestriction} is the Hibernate 6.4+ replacement for the
 * deprecated {@code @Where} referenced in spec D-12; the behaviour is identical.</p>
 */
@Entity
@Table(name = "users")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** Unique across all users (enforced at DB + service layer). */
    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 500)
    private String address;

    /** BCrypt hash. Never returned in API responses. */
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    /** Soft-delete marker. Non-null means deleted (and hidden by @SQLRestriction). */
    @Column(name = "deleted_at")
    private Instant deletedAt;
}
