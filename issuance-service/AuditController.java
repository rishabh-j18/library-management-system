package com.tcs.lms.issuance.controller;

import com.tcs.lms.issuance.dto.response.AuditLogResponse;
import com.tcs.lms.issuance.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Audit log read endpoint (spec ISS-11). MANAGER-only at the Gateway. The log
 * is append-only; there is intentionally no write/update/delete endpoint here.
 */
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@Tag(name = "Audit Log", description = "Append-only audit trail of significant events")
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    @Operation(summary = "Search audit log", description = "Paginated; optional ?eventType=, ?staffId=, ?from=, ?to= (dates).")
    public ResponseEntity<Page<AuditLogResponse>> search(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String staffId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Pageable pageable) {
        Instant fromInstant = from == null ? null : from.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant toInstant = to == null ? null : to.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return ResponseEntity.ok(auditService.search(eventType, staffId, fromInstant, toInstant, pageable));
    }
}
