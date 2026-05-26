package com.tcs.lms.usermanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test verifying the User Management context loads: JPA entities/repos
 * (including the @SQLRestriction soft-delete filter), the security chain with
 * the BCrypt encoder, the mapper, and both controllers.
 *
 * <p>Eureka is disabled and an in-memory H2 URL is used so the test is
 * self-contained and touches neither the on-disk userdb nor a live registry.</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "server.port=0",
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:userdb-test;DB_CLOSE_DELAY=-1"
})
class UserManagementApplicationTests {

    @Test
    void contextLoads() {
        // Successful startup implies the JPA layer (with soft-delete restriction),
        // security config, mapper and controllers are all valid and wireable.
    }
}
