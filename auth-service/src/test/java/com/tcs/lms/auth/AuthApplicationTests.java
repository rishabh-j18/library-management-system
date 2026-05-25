package com.tcs.lms.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test verifying the Auth Service context loads: JPA entities/repos,
 * Security chain, JwtUtil (which decodes the secret at startup), the Feign
 * client and the scheduler all wire correctly.
 *
 * <p>Eureka is disabled and an in-memory H2 URL is used so the test is
 * self-contained and does not touch the on-disk authdb or a live registry.</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "server.port=0",
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:authdb-test;DB_CLOSE_DELAY=-1",
        "jwt.secret=VGVzdFNlY3JldEtleUZvckxNU0F1dGhTZXJ2aWNlVGVzdGluZzEyMzQ1Njc4OTA="
})
class AuthApplicationTests {

    @Test
    void contextLoads() {
        // Successful startup implies the JWT key, security config, JPA layer,
        // Feign client and scheduler are all valid.
    }
}
