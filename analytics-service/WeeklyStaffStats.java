package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Top-staff-of-week stats (spec 5.5 / AN-03). */
@Entity
@Table(name = "weekly_staff_stats")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class WeeklyStaffStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String staffId;
    private String name;
    private String role;
    private Integer transactionCount;
    private LocalDate weekStartDate;
    private Instant computedAt;
}
