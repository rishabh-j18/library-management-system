package com.tcs.lms.catalogue.repository;

import com.tcs.lms.catalogue.entity.BookAuthor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookAuthorRepository extends JpaRepository<BookAuthor, Long> {

    List<BookAuthor> findByBookId(Long bookId);

    List<BookAuthor> findByAuthorId(Long authorId);

    void deleteByBookId(Long bookId);

    /** Author ids linked to a book (for assembling BookResponseDTO). */
    @Query("SELECT ba.authorId FROM BookAuthor ba WHERE ba.bookId = :bookId")
    List<Long> findAuthorIdsByBookId(@Param("bookId") Long bookId);

    /** Book ids linked to an author (for author-name search). */
    @Query("SELECT ba.bookId FROM BookAuthor ba WHERE ba.authorId IN :authorIds")
    List<Long> findBookIdsByAuthorIds(@Param("authorIds") List<Long> authorIds);
}
