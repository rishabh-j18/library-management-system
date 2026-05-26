package com.tcs.lms.catalogue.controller;

import com.tcs.lms.catalogue.dto.request.AuthorRequest;
import com.tcs.lms.catalogue.dto.response.AuthorResponse;
import com.tcs.lms.catalogue.dto.response.MessageResponse;
import com.tcs.lms.catalogue.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Author Module (spec CAT-06). */
@RestController
@RequestMapping("/api/author")
@RequiredArgsConstructor
@Tag(name = "Authors", description = "Author records linked to books via BookAuthors")
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    @Operation(summary = "List authors")
    public ResponseEntity<List<AuthorResponse>> getAll() {
        return ResponseEntity.ok(authorService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get author by id")
    public ResponseEntity<AuthorResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(authorService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create author", description = "Optionally links to a book via bookId.")
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authorService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update author")
    public ResponseEntity<AuthorResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody AuthorRequest request) {
        return ResponseEntity.ok(authorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete author")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        authorService.delete(id);
        return ResponseEntity.ok(new MessageResponse("Author successfully deleted"));
    }
}
