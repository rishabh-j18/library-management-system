package com.tcs.lms.catalogue.service;

import com.tcs.lms.catalogue.dto.request.AuthorRequest;
import com.tcs.lms.catalogue.dto.response.AuthorResponse;
import com.tcs.lms.catalogue.entity.Author;
import com.tcs.lms.catalogue.entity.BookAuthor;
import com.tcs.lms.catalogue.exception.ResourceNotFoundException;
import com.tcs.lms.catalogue.repository.AuthorRepository;
import com.tcs.lms.catalogue.repository.BookAuthorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Author module (spec CAT-06). bookId in a request links the author to a book
 * via the BookAuthors join table (no cross-service DB access).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookAuthorRepository bookAuthorRepository;

    @Transactional(readOnly = true)
    public List<AuthorResponse> getAll() {
        return authorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AuthorResponse getById(Long id) {
        return toResponse(require(id));
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        Author saved = authorRepository.save(
                Author.builder().authorName(request.getAuthorName()).build());
        if (request.getBookId() != null) {
            linkIfAbsent(request.getBookId(), saved.getId());
        }
        log.info("Created author id={} name={}", saved.getId(), saved.getAuthorName());
        return toResponse(saved);
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = require(id);
        author.setAuthorName(request.getAuthorName());
        Author saved = authorRepository.save(author);
        if (request.getBookId() != null) {
            linkIfAbsent(request.getBookId(), saved.getId());
        }
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Author author = require(id);
        author.setDeletedAt(Instant.now());
        authorRepository.save(author);
        log.info("Soft-deleted author id={}", id);
    }

    // --- internal helpers used by BookService ---

    /** Create an author by name and link to a book; returns the author id. */
    @Transactional
    public Long createAndLink(String authorName, Long bookId) {
        Author saved = authorRepository.save(Author.builder().authorName(authorName.trim()).build());
        linkIfAbsent(bookId, saved.getId());
        return saved.getId();
    }

    public AuthorResponse toResponse(Author a) {
        return AuthorResponse.builder().id(a.getId()).authorName(a.getAuthorName()).build();
    }

    private void linkIfAbsent(Long bookId, Long authorId) {
        boolean exists = bookAuthorRepository.findByBookId(bookId).stream()
                .anyMatch(ba -> ba.getAuthorId().equals(authorId));
        if (!exists) {
            bookAuthorRepository.save(BookAuthor.builder().bookId(bookId).authorId(authorId).build());
        }
    }

    private Author require(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found"));
    }
}
