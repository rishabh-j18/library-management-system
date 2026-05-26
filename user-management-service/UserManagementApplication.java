package com.tcs.lms.usermanagement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Entry point for the LMS User Management Service.
 *
 * <p>Per the Final Concept Specification (Section 4.2) this service is the
 * <strong>owner of all staff user data</strong>: profiles, roles, status and
 * the bcrypt password hash. It does <em>not</em> perform authentication &mdash;
 * the Auth Service calls this service to verify credentials.</p>
 *
 * <p>Key enhancements over the raw ILP spec (documented in Section 4.2):
 * soft-delete via {@code deletedAt}, password hash stored here (not in Auth),
 * and a three-state status enum including SUSPENDED.</p>
 *
 * <p>Startup order (spec Section 8.1): this service comes up immediately after
 * Eureka and before Auth, because Auth depends on it for credential lookup.</p>
 */
@Slf4j
@EnableDiscoveryClient
@EnableJpaAuditing
@SpringBootApplication
public class UserManagementApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(UserManagementApplication.class, args).getEnvironment();
        String port = env.getProperty("server.port", "8085");
        String appName = env.getProperty("spring.application.name", "user-management-service");

        log.info("""

                ----------------------------------------------------------
                  '{}' is running!
                  Local Swagger : http://localhost:{}/swagger-ui.html
                  H2 Console    : http://localhost:{}/h2-console
                  Health        : http://localhost:{}/actuator/health
                ----------------------------------------------------------
                """, appName, port, port, port);
    }
}
