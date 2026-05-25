package com.tcs.lms.apigateway.config;

import com.tcs.lms.apigateway.filter.TokenValidationGatewayFilterFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Programmatic route definitions (Java DSL) for the API Gateway.
 *
 * <p>The Final Concept Specification (Section 8.3) sketches the routes in YAML.
 * This project is mandated to use {@code application.properties}, and the Java
 * DSL below is provided as the authoritative, type-safe route configuration so
 * that the per-route application of {@link TokenValidationGatewayFilterFactory}
 * is explicit and unambiguous.</p>
 *
 * <p><strong>Public vs protected split.</strong> The spec routes the whole
 * {@code /api/auth/**} prefix without token validation. That is too broad:
 * {@code /api/auth/login}, {@code /api/auth/refresh} and
 * {@code /api/auth/reset-password/confirm} are genuinely public (no token yet),
 * but {@code /api/auth/validate}, {@code /api/auth/logout},
 * {@code /api/auth/change-password} and {@code /api/auth/reset-password} require
 * a valid token. We therefore split the auth prefix into a public route and a
 * protected route rather than exempting the entire service.</p>
 *
 * <p>All routing targets use {@code lb://service-name} so resolution and
 * load balancing go through Eureka (no hardcoded hosts/ports).</p>
 */
@Configuration
public class GatewayConfig {

    private final TokenValidationGatewayFilterFactory tokenValidation;

    public GatewayConfig(TokenValidationGatewayFilterFactory tokenValidation) {
        this.tokenValidation = tokenValidation;
    }

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        var jwt = tokenValidation.apply(new TokenValidationGatewayFilterFactory.Config());

        return builder.routes()

                // ===========================================================
                // AUTH SERVICE - PUBLIC (no token required)
                // login / refresh / confirm reset: caller has no token yet.
                // ===========================================================
                .route("auth-service-public", r -> r
                        .path("/api/auth/login",
                              "/api/auth/refresh",
                              "/api/auth/reset-password/confirm")
                        .uri("lb://auth-service"))

                // ===========================================================
                // AUTH SERVICE - PROTECTED (token required)
                // validate / logout / change-password / reset-password.
                // Note: /reset-password/confirm above is matched first.
                // ===========================================================
                .route("auth-service-protected", r -> r
                        .path("/api/auth/validate",
                              "/api/auth/logout",
                              "/api/auth/change-password",
                              "/api/auth/reset-password")
                        .filters(f -> f.filter(jwt))
                        .uri("lb://auth-service"))

                // ===========================================================
                // USER MANAGEMENT SERVICE (all protected)
                // ===========================================================
                .route("user-management-service", r -> r
                        .path("/api/admin/users/**")
                        .filters(f -> f.filter(jwt))
                        .uri("lb://user-management-service"))

                // ===========================================================
                // CATALOGUE SERVICE (all protected, load-balanced 8081/8082)
                // ===========================================================
                .route("catalogue-service", r -> r
                        .path("/api/books/**",
                              "/api/metadata/**",
                              "/api/inventory/**",
                              "/api/copies/**",
                              "/api/category/**",
                              "/api/author/**",
                              "/api/catalogue/**")
                        .filters(f -> f.filter(jwt))
                        .uri("lb://catalogue-service"))

                // ===========================================================
                // ISSUANCE SERVICE (all protected)
                // ===========================================================
                .route("issuance-service", r -> r
                        .path("/api/issue/**",
                              "/api/audit/**")
                        .filters(f -> f.filter(jwt))
                        .uri("lb://issuance-service"))

                // ===========================================================
                // ANALYTICS SERVICE (all protected)
                // ===========================================================
                .route("analytics-service", r -> r
                        .path("/api/analytics/**")
                        .filters(f -> f.filter(jwt))
                        .uri("lb://analytics-service"))

                // ===========================================================
                // OPENAPI / SWAGGER AGGREGATION ROUTES
                // ===========================================================
                // The aggregated Swagger UI (served by the Gateway) loads each
                // service's spec through these paths. We rewrite the gateway
                // path /v3/api-docs/{service} to the service's own /v3/api-docs
                // and forward it via lb://. These are unauthenticated so the UI
                // can load specs without a token (acceptable for an internal,
                // localhost-only training deployment).
                .route("auth-docs", r -> r
                        .path("/v3/api-docs/auth")
                        .filters(f -> f.rewritePath("/v3/api-docs/auth", "/v3/api-docs"))
                        .uri("lb://auth-service"))
                .route("users-docs", r -> r
                        .path("/v3/api-docs/users")
                        .filters(f -> f.rewritePath("/v3/api-docs/users", "/v3/api-docs"))
                        .uri("lb://user-management-service"))
                .route("catalogue-docs", r -> r
                        .path("/v3/api-docs/catalogue")
                        .filters(f -> f.rewritePath("/v3/api-docs/catalogue", "/v3/api-docs"))
                        .uri("lb://catalogue-service"))
                .route("issuance-docs", r -> r
                        .path("/v3/api-docs/issuance")
                        .filters(f -> f.rewritePath("/v3/api-docs/issuance", "/v3/api-docs"))
                        .uri("lb://issuance-service"))
                .route("analytics-docs", r -> r
                        .path("/v3/api-docs/analytics")
                        .filters(f -> f.rewritePath("/v3/api-docs/analytics", "/v3/api-docs"))
                        .uri("lb://analytics-service"))

                .build();
    }
}
