package com.tcs.lms.issuance.exception;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Centralised exception handling using RFC-7807 {@link ProblemDetail}
 * (per CLAUDE.md). Maps to the HTTP status mandated by spec Section 4.4 and
 * adds a {@code service} field + timestamp.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String SERVICE_NAME = "issuance-service";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, "not-found");
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException ex, HttpServletRequest req) {
        return build(ex.getStatus(), ex.getMessage(), req, "business-rule");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST,
                details.isBlank() ? "Validation failed" : details, req, "validation-error");
    }

    /**
     * Catalogue/Analytics unreachable or returning an error during a Feign call.
     * A 404 from Catalogue (e.g. copy not found) surfaces as 404; anything else
     * surfaces as 503 so the client can distinguish "not found" from "dependency down".
     */
    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleFeign(FeignException ex, HttpServletRequest req) {
        log.error("Downstream Feign call failed: status={} message={}", ex.status(), ex.getMessage());
        HttpStatus status = ex.status() == 404 ? HttpStatus.NOT_FOUND : HttpStatus.SERVICE_UNAVAILABLE;
        String message = status == HttpStatus.NOT_FOUND
                ? "A referenced resource was not found in a downstream service"
                : "A downstream service (Catalogue/Analytics) is currently unavailable";
        return build(status, message, req, "downstream-error");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error handling {} {}", req.getMethod(), req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", req, "internal-error");
    }

    private ProblemDetail build(HttpStatus status, String detail, HttpServletRequest req, String typeSlug) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(status.getReasonPhrase());
        pd.setType(URI.create("https://lms.tcs.com/problems/" + typeSlug));
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("service", SERVICE_NAME);
        pd.setProperty("timestamp", Instant.now().toString());
        return pd;
    }

    private String formatFieldError(FieldError fe) {
        return fe.getField() + ": " + fe.getDefaultMessage();
    }
}
