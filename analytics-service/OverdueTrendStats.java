package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Daily overdue count for trend charts (spec 5.5 / AN-07). */
@Entity
@Table(name = "overdue_trend_stats",
        indexes = @Index(name = "idx_overdue_date", columnList = "stat_date"))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class OverdueTrendStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "stat_date")
    private LocalDate date;
    private Integer overdueCount;
    private Instant computedAt;
}
