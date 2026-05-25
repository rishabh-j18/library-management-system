package com.tcs.lms.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test verifying that the API Gateway application context loads with the
 * reactive Gateway auto-configuration, the custom filters, the WebClient
 * config and the programmatic routes all wired correctly.
 *
 * <p>Eureka is disabled and the server bound to an ephemeral port so the test
 * neither contacts a live registry nor clashes with a running instance.</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "server.port=0",
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false"
})
class ApiGatewayApplicationTests {

    @Test
    void contextLoads() {
        // Context startup success implies the Gateway, filters, WebClient bean
        // and RouteLocator are all valid and wireable.
    }
}
