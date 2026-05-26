package com.tcs.lms.catalogue.entity;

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
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Aggregate stock counts per book (spec Section 5.3 / CAT-03):
 * { id, bookId, totalCopies, availableCopies, issuedCopies, lostCopies, damagedCopies, updatedAt }.
 * Updated automatically when Copies are added/status-changed/deleted; manual
 * override allowed for Admin corrections.
 */
@Entity
@Table(
        name = "inventory",
        indexes = @Index(name = "idx_inventory_book", columnList = "book_id", unique = true)
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false, unique = true)
    private Long bookId;

    @Column(name = "total_copies", nullable = false)
    @Builder.Default
    private Integer totalCopies = 0;

    @Column(name = "available_copies", nullable = false)
    @Builder.Default
    private Integer availableCopies = 0;

    @Column(name = "issued_copies", nullable = false)
    @Builder.Default
    private Integer issuedCopies = 0;

    @Column(name = "lost_copies", nullable = false)
    @Builder.Default
    private Integer lostCopies = 0;

    @Column(name = "damaged_copies", nullable = false)
    @Builder.Default
    private Integer damagedCopies = 0;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
