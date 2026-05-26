package com.tcs.lms.analytics.client;

import com.tcs.lms.analytics.dto.external.StaffSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Nightly-pull client for the User Management Service over
 * {@code lb://user-management-service} (spec Section 7 / USR-11). Provides staff
 * names + roles for enriching the staff-based analytics.
 */
@FeignClient(name = "user-management-service")
public interface UserManagementClient {

    @GetMapping("/api/users/active-summary")
    List<StaffSummaryDto> getActiveSummary();
}
