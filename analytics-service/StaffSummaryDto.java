package com.tcs.lms.analytics.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.Set;

/** Projection of User Management's active-summary response (spec USR-11). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class StaffSummaryDto {
    private String staffId;
    private String name;
    private Set<String> roles;
    private String status;
}
