package com.tcs.lms.catalogue.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Book (spec Section 5.3):
 * {@code Books { id, title, isbn (UNIQUE), language, pageCount, price,
 *  categoryId (FK->Categories), publisherId, rating, createdAt, updatedAt, deletedAt }}.
 *
 * <p>FKs are kept as plain id columns (categoryId, publisherId) rather than JPA
 * associations, matching the spec's column-based model and keeping the modules
 * loosely coupled within the single Catalogue database.</p>
 *
 * <p>Soft delete via {@link #deletedAt} + {@code @SQLRestriction}. Note: the
 * spec lists language/pageCount/price/rating on both Book and Metadata; they are
 * retained here per the literal data model and mirrored into the dedicated
 * Metadata record (spec CAT-02), which is the authoritative source for those
 * fields.</p>
 */
@Entity
@Table(
        name = "books",
        indexes = {
                @Index(name = "idx_books_isbn", columnList = "isbn", unique = true),
                @Index(name = "idx_books_category", columnList = "category_id")
        }
)
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true)
    private String isbn;

    private String language;

    @Column(name = "page_count")
    private Integer pageCount;

    private Double price;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "publisher_id")
    private Long publisherId;

    private Double rating;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;
}
