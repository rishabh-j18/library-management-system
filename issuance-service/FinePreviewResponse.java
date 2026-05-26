package com.tcs.lms.issuance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Fine preview without returning (spec ISS-05): {currentFineAmount, daysOverdue, dueDate}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinePreviewResponse {
    private Double currentFineAmount;
    private Long daysOverdue;
    private LocalDate dueDate;
}
