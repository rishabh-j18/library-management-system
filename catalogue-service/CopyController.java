package com.tcs.lms.catalogue.controller;

import com.tcs.lms.catalogue.dto.request.CopyRequest;
import com.tcs.lms.catalogue.dto.response.CopyResponse;
import com.tcs.lms.catalogue.dto.response.MessageResponse;
import com.tcs.lms.catalogue.service.CopyService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Copies (Reference) Module (spec CAT-04). Endpoint paths follow the spec
 * exactly: POST /api/copies/create, POST /api/copies/return/{copyId},
 * PUT /api/copies (id in body).
 */
@RestController
@RequestMapping("/api/copies")
@RequiredArgsConstructor
@Tag(name = "Copies", description = "Individual physical copies with per-copy status")
public class CopyController {

    private final CopyService copyService;

    @GetMapping
    @Operation(summary = "List / filter copies", description = "Optional ?status= and ?rackNo= filters (spec CAT-07).")
    public ResponseEntity<List<CopyResponse>> getAll(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "rackNo", required = false) String rackNo) {
        if (status == null && rackNo == null) {
            return ResponseEntity.ok(copyService.getAll());
        }
        return ResponseEntity.ok(copyService.filter(status, rackNo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get copy by id")
    public ResponseEntity<CopyResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(copyService.getById(id));
    }

    @PostMapping("/create")
    @Operation(summary = "Add physical copy", description = "Adds a copy in AVAILABLE state; auto-increments inventory.")
    public ResponseEntity<CopyResponse> create(@Valid @RequestBody CopyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(copyService.create(request));
    }

    @PostMapping("/return/{copyId}")
    @Operation(summary = "Mark copy returned (internal)", description = "Sets status -> AVAILABLE; called by the Issuance Service.")
    public ResponseEntity<CopyResponse> markReturned(@PathVariable Long copyId) {
        return ResponseEntity.ok(copyService.markReturned(copyId));
    }

    @PutMapping
    @Operation(summary = "Update copy", description = "Update status (validated transition) and/or rack info. id in body.")
    public ResponseEntity<CopyResponse> update(@Valid @RequestBody CopyRequest request) {
        return ResponseEntity.ok(copyService.update(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete copy", description = "Blocked if the copy is ISSUED.")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        copyService.delete(id);
        return ResponseEntity.ok(new MessageResponse("Copy successfully deleted"));
    }
}
