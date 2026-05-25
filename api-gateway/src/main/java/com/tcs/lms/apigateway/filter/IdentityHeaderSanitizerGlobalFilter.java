package com.tcs.lms.apigateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Security hardening filter that <strong>strips any inbound</strong>
 * {@code X-Staff-Id} / {@code X-Staff-Role} headers from client requests before
 * routing.
 *
 * <p>These identity headers are trusted by downstream services as proof of the
 * authenticated caller (spec Section 2.3). They must therefore only ever be set
 * by the Gateway's own {@code TokenValidationFilter} after a successful JWT
 * check &mdash; never accepted from an external client. Without this filter a
 * malicious client could simply send {@code X-Staff-Role: ADMIN} and bypass
 * authorization entirely (a header-spoofing / privilege-escalation attack).</p>
 *
 * <p>Runs with {@link Ordered#HIGHEST_PRECEDENCE} so the strip happens before
 * the per-route {@code TokenValidationFilter} re-adds the validated values.</p>
 */
@Slf4j
@Component
public class IdentityHeaderSanitizerGlobalFilter implements GlobalFilter, Ordered {

    private static final String STAFF_ID_HEADER = "X-Staff-Id";
    private static final String STAFF_ROLE_HEADER = "X-Staff-Role";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        boolean spoofed = request.getHeaders().containsKey(STAFF_ID_HEADER)
                || request.getHeaders().containsKey(STAFF_ROLE_HEADER);

        if (spoofed) {
            log.warn("Stripping client-supplied identity headers from inbound request to '{}'",
                    request.getPath().value());
            ServerHttpRequest sanitized = request.mutate()
                    .headers(headers -> {
                        headers.remove(STAFF_ID_HEADER);
                        headers.remove(STAFF_ROLE_HEADER);
                    })
                    .build();
            return chain.filter(exchange.mutate().request(sanitized).build());
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // Run first, before any route-level token validation filter.
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
