package com.tcs.lms.issuance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test verifying the Issuance context loads: JPA entities/repos, the
 * Feign clients (Catalogue/Analytics), the fine calculator, audit service, and
 * all controllers.
 *
 * <p>Eureka is disabled and an in-memory H2 URL is used so the test is
 * self-contained and touches neither the on-disk issuancedb nor a live registry.</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "server.port=0",
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:issuancedb-test;DB_CLOSE_DELAY=-1"
})
class IssuanceApplicationTests {

    @Test
    void contextLoads() {
        // Successful startup implies the entire issuance graph wires correctly.
    }
}
