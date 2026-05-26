package com.tcs.lms.issuance.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Outbound body for the Catalogue Service's PUT /api/copies (matches its
 * CopyRequest). Used to flip copy status to ISSUED on issue.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyUpdateRequest {
    private Long id;
    private Long bookId;
    private String rackNo;
    private String status;   // ISSUED | AVAILABLE | LOST | DAMAGED
}
