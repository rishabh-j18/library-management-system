package com.tcs.lms.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for the Auth Service. The generated spec is exposed at
 * {@code /v3/api-docs} and aggregated by the API Gateway's Swagger UI
 * (spec Section 8.7).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI authServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Auth Service API")
                        .description("Issues and validates JWTs for the Library Management System. "
                                + "Access tokens (15 min) + refresh tokens (7 days). "
                                + "Delegates credential storage to the User Management Service.")
                        .version("1.0.0")
                        .contact(new Contact().name("LMS Platform Team"))
                        .license(new License().name("Internal Training Project")));
    }
}
