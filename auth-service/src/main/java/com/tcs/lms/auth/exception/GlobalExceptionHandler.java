package com.tcs.lms.auth.exception;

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
 * Centralised exception handling for the Auth Service using RFC-7807
 * {@link ProblemDetail} (per the project coding standards in CLAUDE.md).
 *
 * <p>Each handler maps an exception to the HTTP status mandated by the spec
 * (Section 4.1) and enriches the response with a stable {@code service} field
 * and a timestamp so error bodies are consistent across the platform.</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String SERVICE_NAME = "auth-service";

    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials(InvalidCredentialsException ex, HttpServletRequest req) {
        // 401 - deliberately generic message (do not reveal which field failed).
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), req, "invalid-credentials");
    }

    @ExceptionHandler(AccountNotActiveException.class)
    public ProblemDetail handleAccountNotActive(AccountNotActiveException ex, HttpServletRequest req) {
        // 403 - account exists but cannot log in (INACTIVE / SUSPENDED).
        return build(HttpStatus.FORBIDDEN, ex.getMessage(), req, "account-not-active");
    }

    @ExceptionHandler({TokenExpiredException.class, InvalidTokenException.class})
    public ProblemDetail handleTokenProblems(RuntimeException ex, HttpServletRequest req) {
        // 401 - expired / malformed / revoked token.
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), req, "token-invalid");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, "not-found");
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
     * If User Management is down or returns an error during a Feign call, surface
     * a clear 503 rather than a raw stack trace. A 404 from the by-email lookup
     * is intentionally handled in the service layer as invalid credentials, so it
     * should not normally reach here.
     */
    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleFeign(FeignException ex, HttpServletRequest req) {
        log.error("Feign call to a downstream service failed: status={} message={}",
                ex.status(), ex.getMessage());
        HttpStatus status = ex.status() == 404 ? HttpStatus.UNAUTHORIZED : HttpStatus.SERVICE_UNAVAILABLE;
        String message = status == HttpStatus.UNAUTHORIZED
                ? "Invalid credentials"
                : "User Management Service is currently unavailable";
        return build(status, message, req, "downstream-error");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error handling {} {}", req.getMethod(), req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred", req, "internal-error");
    }

    // ---------------------------------------------------------------------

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
