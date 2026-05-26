package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Accumulated staff credit balance (spec 5.5 / AN-02). Credits are earned by
 * staff with >= 90% punctuality and redeemed against fines at Rs.1 : Rs.1.
 * One row per staff member (staffId unique).
 */
@Entity
@Table(name = "staff_credits",
        indexes = @Index(name = "idx_staff_credits_staff", columnList = "staff_id", unique = true))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StaffCredits {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "staff_id", nullable = false, unique = true)
    private String staffId;
    @Column(name = "credit_balance", nullable = false)
    @Builder.Default
    private Double creditBalance = 0.0;
    @Column(name = "last_updated_at")
    private Instant lastUpdatedAt;
}
