package com.tcs.lms.issuance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Final fine details (spec ISS-08): {fineAmount, creditsApplied, finalFineAmount, finePaid}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FineDetailsResponse {
    private Double fineAmount;
    private Double creditsApplied;
    private Double finalFineAmount;
    private Boolean finePaid;
}
