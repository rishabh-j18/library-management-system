package com.tcs.lms.eurekaserver;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.core.env.Environment;

/**
 * Entry point for the LMS Eureka Server.
 *
 * <p>This application is the <strong>service registry</strong> for the entire
 * Library Management System (LMS) microservice platform. Every other service
 * (API Gateway, Auth, User Management, Catalogue, Issuance, Analytics) registers
 * itself here and discovers peers via {@code lb://service-name} URIs resolved
 * through this registry.</p>
 *
 * <p>Per the Final Concept Specification (Section 3.1), this is pure
 * infrastructure: it owns <em>no</em> database and must be started first in the
 * boot sequence:</p>
 *
 * <pre>
 *   Eureka &#8594; User Management &#8594; Auth &#8594; Catalogue &#8594; Issuance &#8594; Analytics &#8594; Gateway
 * </pre>
 *
 * <p>The {@link EnableEurekaServer} annotation activates the embedded Netflix
 * Eureka registry. The dashboard is reachable at {@code http://localhost:8761}.</p>
 */
@Slf4j
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(EurekaServerApplication.class, args).getEnvironment();

        String port = env.getProperty("server.port", "8761");
        String appName = env.getProperty("spring.application.name", "eureka-server");

        log.info("""

                ----------------------------------------------------------
                  '{}' is running!
                  Eureka Dashboard : http://localhost:{}
                  Health Endpoint  : http://localhost:{}/actuator/health
                  Boot sequence    : Eureka -> UserMgmt -> Auth -> Catalogue
                                     -> Issuance -> Analytics -> Gateway
                ----------------------------------------------------------
                """, appName, port, port);
    }
}
