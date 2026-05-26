package com.tcs.lms.usermanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for User Management. Exposed at /v3/api-docs and aggregated
 * by the API Gateway's Swagger UI (spec Section 8.7).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI userManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS User Management Service API")
                        .description("Owns staff profiles, roles, and status for the LMS. "
                                + "Provides credential lookup to the Auth Service and staff "
                                + "summaries to Analytics. Supports soft delete and three-state status.")
                        .version("1.0.0")
                        .contact(new Contact().name("LMS Platform Team"))
                        .license(new License().name("Internal Training Project")));
    }
}
