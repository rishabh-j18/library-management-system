package com.tcs.lms.catalogue.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Book-Author join record (spec Section 5.3):
 * { id, bookId (FK->Books), authorId (FK->Authors) }.
 * Unique (book_id, author_id) prevents duplicate links.
 */
@Entity
@Table(
        name = "book_authors",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_book_author",
                columnNames = {"book_id", "author_id"}
        ),
        indexes = {
                @Index(name = "idx_book_authors_book", columnList = "book_id"),
                @Index(name = "idx_book_authors_author", columnList = "author_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookAuthor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "author_id", nullable = false)
    private Long authorId;
}
