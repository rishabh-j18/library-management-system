package com.tcs.lms.catalogue.controller;

import com.tcs.lms.catalogue.dto.request.BookRequest;
import com.tcs.lms.catalogue.dto.response.BookResponseDTO;
import com.tcs.lms.catalogue.dto.response.ExistsResponse;
import com.tcs.lms.catalogue.dto.response.MessageResponse;
import com.tcs.lms.catalogue.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Book Module (spec CAT-01) + multi-field search (CAT-07).
 * Returns the aggregated {@link BookResponseDTO}.
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Tag(name = "Books", description = "Book management with aggregated details (category, metadata, authors, inventory)")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "List books", description = "Paginated list with aggregated details (soft-deleted excluded).")
    public ResponseEntity<Page<BookResponseDTO>> getAll(Pageable pageable) {
        return ResponseEntity.ok(bookService.getAllBooks(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book", description = "Full aggregated book details.")
    public ResponseEntity<BookResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBook(id));
    }

    @PostMapping
    @Operation(summary = "Create book", description = "Creates a book and cascades to metadata, category, authors, and inventory.")
    public ResponseEntity<BookResponseDTO> create(@Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update book", description = "Updates book and its metadata/category links.")
    public ResponseEntity<BookResponseDTO> update(@PathVariable Long id,
                                                  @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.updateBook(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete book", description = "Blocked if any copy is ISSUED; cascades soft-delete to metadata.")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok(new MessageResponse("Book successfully deleted"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search books", description = "Multi-field search across title, author, ISBN, and category.")
    public ResponseEntity<List<BookResponseDTO>> search(@RequestParam("q") String q) {
        return ResponseEntity.ok(bookService.search(q));
    }

    @GetMapping("/exists/{id}")
    @Operation(summary = "Existence check (internal)", description = "Lightweight check used by the Issuance Service.")
    public ResponseEntity<ExistsResponse> exists(@PathVariable Long id) {
        return ResponseEntity.ok(ExistsResponse.builder().exists(bookService.exists(id)).build());
    }
}
