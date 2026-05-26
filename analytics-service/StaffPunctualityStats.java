package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Rolling 30-day punctuality stats per staff (spec 5.5 / AN-02). */
@Entity
@Table(name = "staff_punctuality_stats")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StaffPunctualityStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String staffId;
    private Integer totalReturns;
    private Integer onTimeReturns;
    private Double punctualityScore;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Instant computedAt;
}
