package com.tcs.lms.catalogue.service;

import com.tcs.lms.catalogue.dto.request.BookRequest;
import com.tcs.lms.catalogue.dto.response.AuthorResponse;
import com.tcs.lms.catalogue.dto.response.BookResponseDTO;
import com.tcs.lms.catalogue.entity.Author;
import com.tcs.lms.catalogue.entity.Book;
import com.tcs.lms.catalogue.entity.Category;
import com.tcs.lms.catalogue.exception.BusinessRuleException;
import com.tcs.lms.catalogue.exception.DuplicateResourceException;
import com.tcs.lms.catalogue.exception.ResourceNotFoundException;
import com.tcs.lms.catalogue.repository.AuthorRepository;
import com.tcs.lms.catalogue.repository.BookAuthorRepository;
import com.tcs.lms.catalogue.repository.BookRepository;
import com.tcs.lms.catalogue.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Book module (spec CAT-01) &mdash; the coordinator across the other five
 * modules (spec D-03).
 *
 * <p>Creating a book cascades to metadata creation, category resolution, author
 * creation, and inventory initialisation. {@link #getBook} assembles the rich
 * {@link BookResponseDTO} from all modules. Soft delete is blocked if any copy
 * is currently ISSUED, and cascades soft-delete to Metadata otherwise.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BookAuthorRepository bookAuthorRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    private final MetadataService metadataService;
    private final InventoryService inventoryService;
    private final CopyService copyService;
    private final CategoryService categoryService;
    private final AuthorService authorService;

    // =====================================================================
    // CAT-01 - Create (cascades to sub-modules)
    // =====================================================================

    @Transactional
    public BookResponseDTO createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("ISBN already registered");
        }

        // Category resolution (create if absent).
        Category category = categoryService.resolveOrCreate(request.getCategoryName());

        // Core book.
        Book book = Book.builder()
                .title(request.getTitle())
                .isbn(request.getIsbn())
                .language(request.getLanguage())
                .pageCount(request.getPageCount())
                .price(request.getPrice())
                .rating(request.getRating())
                .categoryId(category == null ? null : category.getId())
                .build();
        Book saved = bookRepository.save(book);

        // Metadata creation (authoritative for these fields).
        metadataService.createForBook(saved.getId(), request.getLanguage(), request.getPageCount(),
                request.getPrice(), request.getRating(), request.getPublisher());

        // Author creation + linking.
        if (request.getAuthorNames() != null) {
            for (String authorName : request.getAuthorNames()) {
                if (authorName != null && !authorName.isBlank()) {
                    authorService.createAndLink(authorName, saved.getId());
                }
            }
        }

        // Inventory initialisation (starts at zero; copies added via CAT-04).
        inventoryService.ensureForBook(saved.getId());

        log.info("Created book id={} isbn={} (cascaded metadata/category/authors/inventory)",
                saved.getId(), saved.getIsbn());
        return getBook(saved.getId());
    }

    // =====================================================================
    // CAT-01 - Read (aggregated)
    // =====================================================================

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(b -> assemble(b));
    }

    @Transactional(readOnly = true)
    public BookResponseDTO getBook(Long id) {
        Book book = require(id);
        return assemble(book);
    }

    @Transactional(readOnly = true)
    public boolean exists(Long id) {
        return bookRepository.findById(id).isPresent();
    }

    // =====================================================================
    // CAT-01 - Update
    // =====================================================================

    @Transactional
    public BookResponseDTO updateBook(Long id, BookRequest request) {
        Book book = require(id);

        // ISBN uniqueness re-check (allow unchanged).
        if (!book.getIsbn().equalsIgnoreCase(request.getIsbn())
                && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("ISBN already registered");
        }

        Category category = categoryService.resolveOrCreate(request.getCategoryName());
        book.setTitle(request.getTitle());
        book.setIsbn(request.getIsbn());
        book.setLanguage(request.getLanguage());
        book.setPageCount(request.getPageCount());
        book.setPrice(request.getPrice());
        book.setRating(request.getRating());
        book.setCategoryId(category == null ? book.getCategoryId() : category.getId());
        bookRepository.save(book);

        log.info("Updated book id={}", id);
        return getBook(id);
    }

    // =====================================================================
    // CAT-01 - Soft delete (blocked if any copy ISSUED; cascades to metadata)
    // =====================================================================

    @Transactional
    public void deleteBook(Long id) {
        Book book = require(id);
        if (copyService.hasIssuedCopies(id)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "Book has active issued copies");
        }
        book.setDeletedAt(Instant.now());
        bookRepository.save(book);
        // Cascade soft-delete to metadata (authors/inventory retained for history).
        metadataService.softDeleteByBook(id);
        log.info("Soft-deleted book id={} (cascaded metadata)", id);
    }

    // =====================================================================
    // CAT-01 / CAT-07 - Multi-field search
    // =====================================================================

    /**
     * Search across title, ISBN, author name, and category name (spec CAT-01/07).
     * Title/ISBN are queried directly; author and category matches are resolved
     * to book ids and merged into the result, de-duplicated and order-preserving.
     */
    @Transactional(readOnly = true)
    public List<BookResponseDTO> search(String term) {
        if (term == null || term.isBlank()) {
            return List.of();
        }
        String t = term.trim();

        // Ordered, de-duplicated set of matching books.
        Set<Long> bookIds = new LinkedHashSet<>();

        // Title / ISBN matches.
        bookRepository.searchByTitleOrIsbn(t, Pageable.unpaged())
                .forEach(b -> bookIds.add(b.getId()));

        // Author-name matches -> book ids via join table.
        List<Long> authorIds = authorRepository.findByAuthorNameContainingIgnoreCase(t)
                .stream().map(Author::getId).toList();
        if (!authorIds.isEmpty()) {
            bookIds.addAll(bookAuthorRepository.findBookIdsByAuthorIds(authorIds));
        }

        // Category-name matches -> books in those categories.
        List<Long> categoryIds = categoryRepository.findByCategoryNameContainingIgnoreCase(t)
                .stream().map(Category::getId).toList();
        for (Long catId : categoryIds) {
            bookRepository.findByCategoryId(catId).forEach(b -> bookIds.add(b.getId()));
        }

        // Assemble, skipping any ids that resolve to soft-deleted books.
        List<BookResponseDTO> results = new ArrayList<>();
        for (Long bookId : bookIds) {
            bookRepository.findById(bookId).ifPresent(b -> results.add(assemble(b)));
        }
        return results;
    }

    // =====================================================================
    // Assembly of the aggregated BookResponseDTO
    // =====================================================================

    private BookResponseDTO assemble(Book book) {
        // Category
        var categoryResponse = book.getCategoryId() == null ? null
                : categoryRepository.findById(book.getCategoryId())
                    .map(categoryService::toResponse).orElse(null);

        // Authors via join table
        List<Long> authorIds = bookAuthorRepository.findAuthorIdsByBookId(book.getId());
        List<AuthorResponse> authors = new ArrayList<>();
        for (Long authorId : authorIds) {
            authorRepository.findById(authorId)
                    .ifPresent(a -> authors.add(authorService.toResponse(a)));
        }

        return BookResponseDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .isbn(book.getIsbn())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .category(categoryResponse)
                .metadata(metadataService.getByBookId(book.getId()))
                .authors(authors)
                .inventory(inventoryService.getByBookId(book.getId()))
                .copiesCount(copyService.countByBook(book.getId()))
                .build();
    }

    private Book require(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }
}
