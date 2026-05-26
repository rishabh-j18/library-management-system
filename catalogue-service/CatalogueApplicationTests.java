package com.tcs.lms.catalogue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test verifying the Catalogue context loads: all seven JPA entities and
 * repositories (with @SQLRestriction soft-delete filters), the six module
 * services and their controllers, and the OpenAPI config.
 *
 * <p>Eureka is disabled and an in-memory H2 URL is used so the test is
 * self-contained and touches neither the on-disk cataloguedb nor a live registry.</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "server.port=0",
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:cataloguedb-test;DB_CLOSE_DELAY=-1"
})
class CatalogueApplicationTests {

    @Test
    void contextLoads() {
        // Successful startup implies the entire module graph wires correctly.
    }
}
