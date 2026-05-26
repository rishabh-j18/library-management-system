package com.tcs.lms.catalogue.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

/**
 * Book metadata (spec Section 5.3):
 * { id, bookId (FK->Books), language, pageCount, price, rating, publisher, deletedAt }.
 * Each book has exactly one Metadata record (spec CAT-02).
 */
@Entity
@Table(
        name = "metadata",
        indexes = @Index(name = "idx_metadata_book", columnList = "book_id")
)
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Metadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    private String language;

    @Column(name = "page_count")
    private Integer pageCount;

    private Double price;

    private Double rating;

    private String publisher;

    @Column(name = "deleted_at")
    private Instant deletedAt;
}
