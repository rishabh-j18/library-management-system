package com.tcs.lms.catalogue;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Entry point for the LMS Catalogue Service.
 *
 * <p>Per the Final Concept Specification (Section 4.3) this service owns the
 * <strong>entire physical library inventory</strong>. It is one Spring Boot
 * process with one H2 database, internally organised into six modules &mdash;
 * Book, Metadata, Inventory, Copies, Category, Author &mdash; with the Book
 * module coordinating across the others (spec D-03).</p>
 *
 * <p><strong>Load balancing (spec 3.1 / CAT-08).</strong> Two instances run on
 * ports 8081 and 8082, both registering with Eureka under the single service
 * name {@code catalogue-service}. The Gateway's {@code lb://catalogue-service}
 * then round-robins between them. Both instances share the same
 * {@code ./data/cataloguedb} file via H2 {@code AUTO_SERVER=TRUE}. Start the
 * second instance with:</p>
 *
 * <pre>java -jar catalogue-service-1.0.0.jar --server.port=8082</pre>
 */
@Slf4j
@EnableDiscoveryClient
@EnableJpaAuditing
@SpringBootApplication
public class CatalogueApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(CatalogueApplication.class, args).getEnvironment();
        String port = env.getProperty("server.port", "8081");
        String appName = env.getProperty("spring.application.name", "catalogue-service");

        log.info("""

                ----------------------------------------------------------
                  '{}' instance is running on port {}!
                  Local Swagger : http://localhost:{}/swagger-ui.html
                  H2 Console    : http://localhost:{}/h2-console
                  Health        : http://localhost:{}/actuator/health
                  LB demo       : http://localhost:{}/api/catalogue/instance
                ----------------------------------------------------------
                """, appName, port, port, port, port, port);
    }
}
