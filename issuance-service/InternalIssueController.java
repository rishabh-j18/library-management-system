package com.tcs.lms.issuance.controller;

import com.tcs.lms.issuance.dto.response.ExistsDto;
import com.tcs.lms.issuance.service.IssuanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal route used by the User Management Service to enforce the USR-05 rule
 * (a user cannot be soft-deleted while they have active issues). This closes the
 * IssuanceGuard seam left open in User Management.
 *
 * <p>Exposed under /api/issue so it routes through the Gateway's issuance path;
 * it returns the same {exists}-style shape for a lightweight check.</p>
 */
@RestController
@RequestMapping("/api/issue")
@RequiredArgsConstructor
@Tag(name = "Issuance (Internal)", description = "Service-to-service checks")
public class InternalIssueController {

    private final IssuanceService issuanceService;

    @GetMapping("/member/{staffId}/has-active")
    @Operation(summary = "Has active issues? (internal)",
            description = "Returns {exists:true} if the staff member currently has any ISSUED records (USR-05).")
    public ResponseEntity<ExistsDto> hasActiveIssues(@PathVariable String staffId) {
        boolean active = issuanceService.hasActiveIssues(staffId);
        return ResponseEntity.ok(ExistsDto.builder().exists(active).build());
    }
}
