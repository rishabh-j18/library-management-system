package com.tcs.lms.analytics.dto.response;

import lombok.*;

import java.time.Instant;

/** Inventory health score (spec AN-06). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class InventoryHealthResponse {
    private Double healthScore;
    private Integer available;
    private Integer issued;
    private Integer damaged;
    private Integer lost;
    private Instant computedAt;
}
