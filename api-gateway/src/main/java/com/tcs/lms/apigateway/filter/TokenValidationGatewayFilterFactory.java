package com.tcs.lms.apigateway.filter;

import com.tcs.lms.apigateway.dto.TokenValidationResponse;
import com.tcs.lms.apigateway.exception.GatewayErrorWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Gateway filter that enforces JWT authentication on protected routes.
 *
 * <p>Registered under the name <strong>{@code TokenValidationFilter}</strong>,
 * which is how it is referenced from the route definitions in
 * {@code application.properties} (spec Section 8.3). Spring Cloud Gateway maps
 * a filter factory class named {@code XxxGatewayFilterFactory} to the filter
 * name {@code Xxx}, so this class produces the {@code TokenValidation} filter
 * (the route config uses the full {@code TokenValidationFilter} alias declared
 * via {@link #name()}).</p>
 *
 * <p><strong>Flow (spec AUTH-03):</strong></p>
 * <ol>
 *   <li>Extract the {@code Authorization: Bearer &lt;token&gt;} header.</li>
 *   <li>Call {@code lb://auth-service/api/auth/validate} reactively, passing the
 *       token through. Auth Service returns {@code {staffId, role}} or 401.</li>
 *   <li>On success, mutate the request to add {@code X-Staff-Id} and
 *       {@code X-Staff-Role} headers, then continue the filter chain.</li>
 *   <li>On any failure, short-circuit with a JSON 401/503 error body.</li>
 * </ol>
 *
 * <p>The filter is entirely non-blocking: the Auth Service call returns a
 * {@link Mono} that is composed into the chain rather than blocked on.</p>
 */
@Slf4j
@Component
public class TokenValidationGatewayFilterFactory
        extends AbstractGatewayFilterFactory<TokenValidationGatewayFilterFactory.Config> {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String STAFF_ID_HEADER = "X-Staff-Id";
    private static final String STAFF_ROLE_HEADER = "X-Staff-Role";

    /** Auth Service validation endpoint, resolved via Eureka load balancing. */
    private static final String AUTH_VALIDATE_URI = "lb://auth-service/api/auth/validate";

    private final WebClient.Builder webClientBuilder;

    public TokenValidationGatewayFilterFactory(WebClient.Builder webClientBuilder) {
        super(Config.class);
        this.webClientBuilder = webClientBuilder;
    }

    /**
     * The filter name used in route definitions. Declaring it explicitly lets
     * the properties file reference either {@code TokenValidation} or, as the
     * spec writes it, {@code TokenValidationFilter}.
     */
    @Override
    public String name() {
        return "TokenValidationFilter";
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getPath().value();

            // 1. Extract and sanity-check the Authorization header.
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
                log.warn("Rejected request to '{}': missing or malformed Authorization header", path);
                return GatewayErrorWriter.write(exchange, HttpStatus.UNAUTHORIZED,
                        "Missing or invalid Authorization header");
            }

            String token = authHeader.substring(BEARER_PREFIX.length()).trim();
            if (token.isEmpty()) {
                log.warn("Rejected request to '{}': empty bearer token", path);
                return GatewayErrorWriter.write(exchange, HttpStatus.UNAUTHORIZED,
                        "Empty bearer token");
            }

            // 2. Call Auth Service to validate the token (non-blocking).
            return webClientBuilder.build()
                    .get()
                    .uri(AUTH_VALIDATE_URI)
                    .header(HttpHeaders.AUTHORIZATION, authHeader)
                    .retrieve()
                    .bodyToMono(TokenValidationResponse.class)
                    .flatMap(validation -> {
                        // 3. Success: forward identity downstream as headers.
                        if (validation.getStaffId() == null || validation.getRole() == null) {
                            log.warn("Auth Service returned an incomplete validation payload for '{}'", path);
                            return GatewayErrorWriter.write(exchange, HttpStatus.UNAUTHORIZED,
                                    "Token validation returned an incomplete identity");
                        }

                        log.debug("Authenticated staffId={} role={} for path '{}'",
                                validation.getStaffId(), validation.getRole(), path);

                        ServerHttpRequest mutated = exchange.getRequest().mutate()
                                .header(STAFF_ID_HEADER, validation.getStaffId())
                                .header(STAFF_ROLE_HEADER, validation.getRole())
                                .build();

                        return chain.filter(exchange.mutate().request(mutated).build());
                    })
                    .onErrorResume(error -> {
                        // 4. Distinguish a rejected token (4xx) from Auth being down.
                        if (error instanceof org.springframework.web.reactive.function.client.WebClientResponseException wcre) {
                            HttpStatus status = HttpStatus.resolve(wcre.getStatusCode().value());
                            log.warn("Auth Service rejected token for '{}' with status {}", path, status);
                            return GatewayErrorWriter.write(exchange, HttpStatus.UNAUTHORIZED,
                                    "Token validation failed");
                        }
                        log.error("Auth Service unreachable while validating token for '{}': {}",
                                path, error.getMessage());
                        return GatewayErrorWriter.write(exchange, HttpStatus.SERVICE_UNAVAILABLE,
                                "Authentication service is currently unavailable");
                    });
        };
    }

    /**
     * Configuration holder for the filter. No options are required today, but
     * having a typed config keeps the filter extensible (e.g. per-route opt-outs
     * could be added here later).
     */
    public static class Config {
        // Intentionally empty - reserved for future per-route options.
    }
}
