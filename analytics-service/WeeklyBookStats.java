package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Most-active-book-of-week stats (spec 5.5 / AN-01). */
@Entity
@Table(name = "weekly_book_stats")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class WeeklyBookStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long bookId;
    private String title;
    private String author;
    private String category;
    private Integer issueCount;
    private LocalDate weekStartDate;
    private Instant computedAt;
}
