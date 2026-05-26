package com.tcs.lms.analytics;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test verifying the Analytics context loads: all 9 JPA entities/repos,
 * the three Feign clients (Issuance/Catalogue/User Management), the compute,
 * query and credit services, the scheduler, and the controller.
 *
 * <p>Eureka is disabled, the startup warm-up run is left off, and an in-memory
 * H2 URL is used so the test is self-contained and touches neither the on-disk
 * analyticsdb nor a live registry. The @Scheduled cron will not fire during the
 * short test run.</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "server.port=0",
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false",
        "analytics.scheduler.run-on-startup=false",
        "spring.datasource.url=jdbc:h2:mem:analyticsdb-test;DB_CLOSE_DELAY=-1"
})
class AnalyticsApplicationTests {

    @Test
    void contextLoads() {
        // Successful startup implies the entire analytics graph wires correctly.
    }
}
