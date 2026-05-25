package com.tcs.lms.apigateway.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Provides a <strong>load-balanced</strong> {@link WebClient.Builder} so the
 * JWT validation filter can call the Auth Service through a {@code lb://}
 * URI ({@code lb://auth-service/api/auth/validate}).
 *
 * <p>The {@link LoadBalanced} annotation wires Spring Cloud LoadBalancer into
 * the builder, enabling Eureka-backed service discovery and client-side
 * round-robin between Auth Service instances. Without this annotation the
 * {@code lb://} scheme would not be resolved and the call would fail.</p>
 */
@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
