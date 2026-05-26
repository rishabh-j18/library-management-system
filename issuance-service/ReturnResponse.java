package com.tcs.lms.issuance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Return response (spec ISS-02). Wraps the updated record plus fine context so
 * the Librarian can decide whether to apply credits. availableCredits and
 * applicableCredits are populated only when a fine is due and credits exist.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnResponse {
    private IssueRecordResponse record;
    private Double fineAmount;
    private Double availableCredits;
    private Double applicableCredits;
    private String message;
}
