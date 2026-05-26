package com.tcs.lms.analytics.client;

import com.tcs.lms.analytics.dto.external.IssueRecordDto;
import com.tcs.lms.analytics.dto.external.StaffTxnSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Nightly-pull client for the Issuance Service over {@code lb://issuance-service}
 * (spec Section 7). Used only by the scheduled job, never on a user request.
 */
@FeignClient(name = "issuance-service")
public interface IssuanceClient {

    /** All issue records, optionally within a date window (spec ISS-06/10). */
    @GetMapping("/api/issue/all")
    List<IssueRecordDto> getAllIssues(@RequestParam(value = "from", required = false) String from,
                                      @RequestParam(value = "to", required = false) String to);

    /** Records with fines, for the fine summary (spec ISS-12). */
    @GetMapping("/api/issue/fines")
    List<IssueRecordDto> getFines();

    /** All currently overdue records (spec ISS-09). */
    @GetMapping("/api/issue/overdue")
    List<IssueRecordDto> getOverdue();

    /** Per-staff transaction counts (spec ISS-12). */
    @GetMapping("/api/issue/staff-summary")
    List<StaffTxnSummaryDto> getStaffSummary(@RequestParam(value = "from", required = false) String from,
                                             @RequestParam(value = "to", required = false) String to);
}
