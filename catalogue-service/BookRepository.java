package com.tcs.lms.catalogue.repository;

import com.tcs.lms.catalogue.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Book}. Soft-deleted books are auto-excluded by the
 * entity's @SQLRestriction.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    List<Book> findByCategoryId(Long categoryId);

    boolean existsByCategoryId(Long categoryId);

    /**
     * Multi-field search across title and ISBN (book-owned fields). Author and
     * category name matches are merged in the service layer (spec CAT-01/CAT-07).
     */
    @Query("""
            SELECT b FROM Book b
            WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(b.isbn)  LIKE LOWER(CONCAT('%', :term, '%'))
            """)
    Page<Book> searchByTitleOrIsbn(@Param("term") String term, Pageable pageable);
}
