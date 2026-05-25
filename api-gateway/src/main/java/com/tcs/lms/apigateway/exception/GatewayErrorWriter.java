package com.tcs.lms.apigateway.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcs.lms.apigateway.dto.GatewayErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Utility for writing a consistent JSON error body directly to the reactive
 * response and short-circuiting the filter chain.
 *
 * <p>Because the Gateway is reactive (WebFlux), errors cannot be thrown as
 * exceptions and handled by a servlet {@code @ControllerAdvice}. Instead the
 * filter sets the status, serialises a {@link GatewayErrorResponse} and writes
 * it to the response buffer, returning the resulting {@link Mono}.</p>
 */
@Slf4j
public final class GatewayErrorWriter {

    /** Shared mapper configured for Java 8 date/time is unnecessary here since we pre-format. */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private GatewayErrorWriter() {
        // utility class - no instances
    }

    /**
     * Write a JSON error response and complete the exchange.
     *
     * @param exchange the current server exchange
     * @param status   the HTTP status to return
     * @param message  a human-readable explanation
     * @return a {@link Mono} that completes once the body has been written
     */
    public static Mono<Void> write(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        GatewayErrorResponse body = GatewayErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(exchange.getRequest().getPath().value())
                .service("api-gateway")
                .build();

        byte[] bytes;
        try {
            bytes = MAPPER.writeValueAsBytes(body);
        } catch (Exception e) {
            // Extremely unlikely; fall back to a minimal payload.
            log.error("Failed to serialise gateway error response", e);
            bytes = ("{\"status\":" + status.value() + ",\"message\":\"" + message + "\"}")
                    .getBytes(StandardCharsets.UTF_8);
        }

        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
