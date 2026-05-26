package com.tcs.lms.issuance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Transaction record for a borrowed copy (spec Section 5.4).
 *
 * <p>Links the staff member who issued the book ({@code issuedByStaffId}), a
 * specific copy ({@code copyId}), its book, issue/due/return dates, the fine,
 * credits applied, the final fine, and payment state.</p>
 */
@Entity
@Table(
        name = "issue_record",
        indexes = {
                @Index(name = "idx_issue_copy", columnList = "copy_id"),
                @Index(name = "idx_issue_staff", columnList = "issued_by_staff_id"),
                @Index(name = "idx_issue_status", columnList = "status")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class IssueRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "copy_id", nullable = false)
    private Long copyId;

    @Column(name = "book_id")
    private Long bookId;

    @Column(name = "issued_by_staff_id", nullable = false)
    private String issuedByStaffId;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private IssueStatus status = IssueStatus.ISSUED;

    @Column(name = "fine_amount", nullable = false)
    @Builder.Default
    private Double fineAmount = 0.0;

    @Column(name = "credits_applied", nullable = false)
    @Builder.Default
    private Double creditsApplied = 0.0;

    @Column(name = "final_fine_amount", nullable = false)
    @Builder.Default
    private Double finalFineAmount = 0.0;

    @Column(name = "fine_paid", nullable = false)
    @Builder.Default
    private Boolean finePaid = false;

    @Column(name = "fine_paid_date")
    private LocalDate finePaidDate;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
