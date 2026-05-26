package com.tcs.lms.issuance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.Instant;

/**
 * Append-only audit log (spec Section 5.4 / ISS-11). Never updated or deleted.
 * Records all significant write events with staffId, timestamp, eventType and
 * the affected entity id.
 *
 * <p>Event types (spec ISS-11): BOOK_ISSUED, BOOK_RETURNED, FINE_PAID,
 * CREDITS_APPLIED, COPY_STATUS_CHANGED, USER_ACTIVATED, USER_DEACTIVATED,
 * USER_SUSPENDED.</p>
 */
@Entity
@Table(
        name = "audit_log",
        indexes = {
                @Index(name = "idx_audit_event", columnList = "event_type"),
                @Index(name = "idx_audit_staff", columnList = "performed_by_staff_id"),
                @Index(name = "idx_audit_time", columnList = "timestamp")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_type", nullable = false, length = 40)
    private String eventType;

    @Column(name = "entity_id")
    private String entityId;

    @Column(name = "performed_by_staff_id")
    private String performedByStaffId;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(length = 500)
    private String notes;
}
