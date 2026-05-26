package com.tcs.lms.analytics.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.time.LocalDate;

/**
 * Projection of the Issuance Service's IssueRecordResponse (fields Analytics
 * needs for aggregation). Unknown fields ignored.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IssueRecordDto {
    private Long id;
    private Long copyId;
    private Long bookId;
    private String issuedByStaffId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;            // ISSUED | RETURNED | OVERDUE
    private Double fineAmount;
    private Double creditsApplied;
    private Double finalFineAmount;
    private Boolean finePaid;
}
