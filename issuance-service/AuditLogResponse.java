package com.tcs.lms.issuance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Audit log entry (spec ISS-11). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    private Long id;
    private String eventType;
    private String entityId;
    private String performedByStaffId;
    private Instant timestamp;
    private String notes;
}
