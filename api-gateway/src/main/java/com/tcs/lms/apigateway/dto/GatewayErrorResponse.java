package com.tcs.lms.apigateway.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard error response body, aligned with the Standard Error Response DTO
 * defined in the Final Concept Specification (Section 9).
 *
 * <p>Used when the Gateway itself rejects a request (e.g. missing or invalid
 * JWT, or the Auth Service being unreachable) so that clients receive a
 * consistent error shape regardless of whether the error originated at the
 * Gateway or a downstream service.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GatewayErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private String service;
}
