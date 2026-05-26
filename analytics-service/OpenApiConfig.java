package com.tcs.lms.analytics.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for the Analytics Service. Exposed at /v3/api-docs and
 * aggregated by the API Gateway's Swagger UI (spec Section 8.7).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI analyticsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Analytics Service API")
                        .description("Batch-computes analytics nightly and serves the Spotlight widget, "
                                + "staff credits, punctuality scores, and trend reports. Read endpoints "
                                + "serve only from the pre-aggregated analytics-db (no real-time fan-out).")
                        .version("1.0.0")
                        .contact(new Contact().name("LMS Platform Team"))
                        .license(new License().name("Internal Training Project")));
    }
}
