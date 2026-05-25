package com.tcs.lms.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the LMS Authentication Service.
 *
 * <p>Per the Final Concept Specification (Section 4.1) this service:</p>
 * <ul>
 *   <li>Issues short-lived access tokens (JWT, 15 min) and long-lived refresh
 *       tokens (UUID, 7 days, stored and revocable).</li>
 *   <li>Validates tokens for the API Gateway via {@code GET /api/auth/validate}.</li>
 *   <li>Does <strong>not</strong> own staff data &mdash; it calls the User
 *       Management Service (via OpenFeign over {@code lb://}) to verify
 *       credentials and status.</li>
 * </ul>
 *
 * <p>Enabled features:</p>
 * <ul>
 *   <li>{@link EnableDiscoveryClient} &mdash; register with Eureka.</li>
 *   <li>{@link EnableFeignClients} &mdash; declarative User Management client.</li>
 *   <li>{@link EnableScheduling} &mdash; periodic purge of expired tokens.</li>
 *   <li>{@link EnableJpaAuditing} &mdash; auto-populates {@code createdAt} etc.</li>
 * </ul>
 */
@Slf4j
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
@EnableJpaAuditing
@SpringBootApplication
public class AuthApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(AuthApplication.class, args).getEnvironment();
        String port = env.getProperty("server.port", "8084");
        String appName = env.getProperty("spring.application.name", "auth-service");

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
