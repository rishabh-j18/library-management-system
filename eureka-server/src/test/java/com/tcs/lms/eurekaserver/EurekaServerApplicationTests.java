package com.tcs.lms.eurekaserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test verifying that the Eureka Server Spring application context
 * loads successfully with the Eureka Server auto-configuration in place.
 *
 * <p>The Eureka client is fully disabled for the test run so that no attempt
 * is made to bind/register against a live registry, and the server is bound
 * to an ephemeral port to avoid clashing with a locally running instance.</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "server.port=0",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false"
})
class EurekaServerApplicationTests {

    @Test
    void contextLoads() {
        // If the application context starts without error, the Eureka Server
        // configuration is valid. No assertions required.
    }
}
