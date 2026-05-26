package com.tcs.lms.analytics.dto.response;

import lombok.*;

import java.time.Instant;

/**
 * Aggregated Spotlight payload (spec AN-09). Angular renders the whole widget
 * from this single response - no parallel calls.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SpotlightResponse {
    private TopBookResponse topBook;
    private TopStaffResponse topStaff;
    private InventoryHealthResponse inventoryHealth;
    private Instant computedAt;
}
