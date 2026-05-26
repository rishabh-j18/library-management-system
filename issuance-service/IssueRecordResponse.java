package com.tcs.lms.issuance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Standard IssueRecord representation returned by most endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueRecordResponse {
    private Long id;
    private Long copyId;
    private Long bookId;
    private String issuedByStaffId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;
    private Double fineAmount;
    private Double creditsApplied;
    private Double finalFineAmount;
    private Boolean finePaid;
    private LocalDate finePaidDate;
}
