package com.tcs.lms.analytics;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the LMS Analytics Service.
 *
 * <p>Per the Final Concept Specification (Section 4.5) this service
 * <strong>batch-computes</strong> analytics nightly via {@code @Scheduled} jobs
 * (spec D-08). It pulls data from Issuance, Catalogue, and User Management,
 * stores pre-aggregated results in its own DB, and serves the Spotlight widget
 * and the staff credits system. Read endpoints <em>never</em> fan out to other
 * services in real time &mdash; they read only from {@code analytics-db}, which
 * is what lets the Spotlight widget load in milliseconds.</p>
 *
 * <p>Enabled features:</p>
 * <ul>
 *   <li>{@link EnableDiscoveryClient} &mdash; register with Eureka.</li>
 *   <li>{@link EnableFeignClients} &mdash; nightly pull clients.</li>
 *   <li>{@link EnableScheduling} &mdash; the midnight aggregation job.</li>
 * </ul>
 *
 * <p>Startup order (spec 8.1): Analytics comes up last among the data services
 * (before the Gateway), since its scheduled pulls depend on the others.</p>
 */
@Slf4j
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
@SpringBootApplication
public class AnalyticsApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(AnalyticsApplication.class, args).getEnvironment();
        String port = env.getProperty("server.port", "8086");
        String appName = env.getProperty("spring.application.name", "analytics-service");

        log.info("""

                ----------------------------------------------------------
                  '{}' is running on port {}!
                  Local Swagger : http://localhost:{}/swagger-ui.html
                  H2 Console    : http://localhost:{}/h2-console
                  Health        : http://localhost:{}/actuator/health
                  Spotlight     : http://localhost:{}/api/analytics/spotlight
                ----------------------------------------------------------
                """, appName, port, port, port, port, port);
    }
}
