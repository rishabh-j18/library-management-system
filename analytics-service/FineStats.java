package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Pre-aggregated fine collection summary (spec 5.5 / AN-05). */
@Entity
@Table(name = "fine_stats")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FineStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double totalGenerated;
    private Double totalPaid;
    private Double totalCreditOffset;
    private Double totalOutstanding;
    /** "weekly" | "monthly" */
    private String periodType;
    private LocalDate periodStart;
    private Instant computedAt;
}
