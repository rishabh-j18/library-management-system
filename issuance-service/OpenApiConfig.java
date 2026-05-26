package com.tcs.lms.issuance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for the Issuance Service. Exposed at /v3/api-docs and
 * aggregated by the API Gateway's Swagger UI (spec Section 8.7).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI issuanceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Issuance Service API")
                        .description("Owns the book borrowing lifecycle: issue, return, fines, "
                                + "credits, payment, overdue, reporting, and an append-only audit log. "
                                + "Coordinates with Catalogue (copy status) and Analytics (credits).")
                        .version("1.0.0")
                        .contact(new Contact().name("LMS Platform Team"))
                        .license(new License().name("Internal Training Project")));
    }
}
