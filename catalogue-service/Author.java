package com.tcs.lms.catalogue.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

/**
 * Author (spec Section 5.3): { id, authorName, deletedAt }.
 *
 * <p>Per spec CAT-06, the relationship to books is via the BookAuthors join
 * table; the controller convenience field bookId is handled in DTOs, not as a
 * cross-entity reference here (no cross-service DB access).</p>
 */
@Entity
@Table(name = "authors")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "author_name", nullable = false)
    private String authorName;

    @Column(name = "deleted_at")
    private Instant deletedAt;
}
