package com.tcs.lms.usermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * INTERNAL staff summary returned by GET /api/users/active-summary (spec USR-11),
 * consumed by the Analytics Service for enrichment: {staffId, name, role, status}.
 * 'roles' (plural) is included since a user may hold multiple roles.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffSummaryResponse {
    private String staffId;
    private String name;
    private Set<String> roles;
    private String status;
}
