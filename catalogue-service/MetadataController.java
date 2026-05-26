package com.tcs.lms.catalogue.controller;

import com.tcs.lms.catalogue.dto.request.MetadataRequest;
import com.tcs.lms.catalogue.dto.response.MessageResponse;
import com.tcs.lms.catalogue.dto.response.MetadataResponse;
import com.tcs.lms.catalogue.service.MetadataService;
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

/** Metadata Module (spec CAT-02). */
@RestController
@RequestMapping("/api/metadata")
@RequiredArgsConstructor
@Tag(name = "Metadata", description = "Per-book metadata: language, pageCount, price, rating, publisher")
public class MetadataController {

    private final MetadataService metadataService;

    @GetMapping
    @Operation(summary = "List metadata")
    public ResponseEntity<List<MetadataResponse>> getAll() {
        return ResponseEntity.ok(metadataService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get metadata by id")
    public ResponseEntity<MetadataResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(metadataService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create metadata")
    public ResponseEntity<MetadataResponse> create(@Valid @RequestBody MetadataRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(metadataService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update metadata")
    public ResponseEntity<MetadataResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody MetadataRequest request) {
        return ResponseEntity.ok(metadataService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete metadata")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        metadataService.delete(id);
        return ResponseEntity.ok(new MessageResponse("Metadata successfully deleted"));
    }
}
