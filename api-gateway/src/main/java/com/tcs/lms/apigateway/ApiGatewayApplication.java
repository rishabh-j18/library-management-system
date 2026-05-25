package com.tcs.lms.apigateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.core.env.Environment;

/**
 * Entry point for the LMS API Gateway.
 *
 * <p>The Gateway is the <strong>single entry point</strong> for all client
 * (Angular) traffic into the Library Management System. Per the Final Concept
 * Specification (Sections 3.1 &amp; 3.2) it is responsible for:</p>
 *
 * <ul>
 *   <li>Routing every request to the correct downstream service via
 *       Eureka-resolved {@code lb://service-name} URIs (no hardcoded hosts).</li>
 *   <li>Validating the caller's JWT on every protected route by calling
 *       {@code lb://auth-service/api/auth/validate}.</li>
 *   <li>Forwarding the resolved identity downstream as the
 *       {@code X-Staff-Id} and {@code X-Staff-Role} headers.</li>
 *   <li>Aggregating each service's OpenAPI spec into one Swagger UI at
 *       {@code /swagger-ui.html}.</li>
 * </ul>
 *
 * <p>This is pure infrastructure: it owns no database. Per the spec's startup
 * order it is started <em>last</em>, after Auth Service and the downstream
 * services are already registered with Eureka:</p>
 *
 * <pre>
 *   Eureka &#8594; User Management &#8594; Auth &#8594; Catalogue &#8594; Issuance &#8594; Analytics &#8594; Gateway
 * </pre>
 */
@Slf4j
@EnableDiscoveryClient
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(ApiGatewayApplication.class, args).getEnvironment();

        String port = env.getProperty("server.port", "8080");
        String appName = env.getProperty("spring.application.name", "api-gateway");

        log.info("""

                ----------------------------------------------------------
                  '{}' is running!
                  Gateway base URL : http://localhost:{}
                  Aggregated Swagger: http://localhost:{}/swagger-ui.html
                  Health Endpoint   : http://localhost:{}/actuator/health
                  Gateway Routes    : http://localhost:{}/actuator/gateway/routes
                ----------------------------------------------------------
                """, appName, port, port, port, port);
    }
}
