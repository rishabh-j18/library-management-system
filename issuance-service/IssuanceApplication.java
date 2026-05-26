package com.tcs.lms.issuance;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Entry point for the LMS Issuance Service.
 *
 * <p>Per the Final Concept Specification (Section 4.4) this service owns the
 * <strong>full book borrowing lifecycle</strong>: issue, return, fine
 * calculation, credit application, fine payment, overdue tracking, reporting,
 * and an append-only audit log.</p>
 *
 * <p>It coordinates with two other services over {@code lb://} (spec Section 7):</p>
 * <ul>
 *   <li><strong>Catalogue</strong> &mdash; verify a copy is AVAILABLE before
 *       issue, flip copy status on issue/return, check book existence.</li>
 *   <li><strong>Analytics</strong> &mdash; check available staff credits on
 *       return and deduct them when a Librarian applies credits.</li>
 * </ul>
 */
@Slf4j
@EnableDiscoveryClient
@EnableFeignClients
@EnableJpaAuditing
@SpringBootApplication
public class IssuanceApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(IssuanceApplication.class, args).getEnvironment();
        String port = env.getProperty("server.port", "8083");
        String appName = env.getProperty("spring.application.name", "issuance-service");

        log.info("""

                ----------------------------------------------------------
                  '{}' is running on port {}!
                  Local Swagger : http://localhost:{}/swagger-ui.html
                  H2 Console    : http://localhost:{}/h2-console
                  Health        : http://localhost:{}/actuator/health
                ----------------------------------------------------------
                """, appName, port, port, port, port);
    }
}
