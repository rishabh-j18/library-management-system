package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Category issue-trend stats over 30 days (spec 5.5 / AN-04). */
@Entity
@Table(name = "category_trend_stats")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CategoryTrendStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long categoryId;
    private String categoryName;
    private Integer issueCount;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Instant computedAt;
}
