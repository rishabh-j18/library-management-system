package com.tcs.lms.catalogue.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for the Catalogue Service. Exposed at /v3/api-docs and
 * aggregated by the API Gateway's Swagger UI (spec Section 8.7).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI catalogueOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Catalogue Service API")
                        .description("Owns the physical library inventory across six modules: "
                                + "Book, Metadata, Inventory, Copies, Category, Author. "
                                + "Runs as two load-balanced instances (8081/8082) sharing one H2 database.")
                        .version("1.0.0")
                        .contact(new Contact().name("LMS Platform Team"))
                        .license(new License().name("Internal Training Project")));
    }
}
