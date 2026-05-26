package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Per-staff weekly activity summary (spec 5.5 / AN-08). */
@Entity
@Table(name = "staff_activity_summary")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StaffActivitySummary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String staffId;
    private String name;
    private Integer issuesProcessed;
    private Integer returnsProcessed;
    private Double finesCollected;
    private Double creditsApplied;
    private LocalDate weekOf;
    private Instant computedAt;
}
