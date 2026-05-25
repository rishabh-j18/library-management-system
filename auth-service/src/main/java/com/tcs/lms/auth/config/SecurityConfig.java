package com.tcs.lms.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration for the Auth Service.
 *
 * <p><strong>Design note.</strong> In this architecture the API Gateway is the
 * primary authentication boundary (it calls {@code /api/auth/validate} and
 * forwards {@code X-Staff-Id}/{@code X-Staff-Role}). The Auth Service itself is
 * reached either through the Gateway or directly during development, and its
 * endpoints manage their own logic (e.g. login verifies the password, change-
 * password reads the token from the header). The filter chain is therefore
 * <em>stateless</em> and permits the Auth endpoints, leaving credential and
 * token checks to the service layer. CSRF is disabled because the service is a
 * stateless REST API using bearer tokens, not cookies.</p>
 *
 * <p>BCrypt is exposed as the {@link PasswordEncoder} used to compare the
 * password against the hash returned by User Management (spec AUTH-01) and to
 * encode new passwords on change/reset (spec AUTH-05 / AUTH-06).</p>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Stateless REST API with bearer tokens: no CSRF, no session.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Allow the H2 console to render in a frame (dev only).
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .authorizeHttpRequests(auth -> auth
                        // Auth endpoints: handled by the service layer / Gateway.
                        .requestMatchers("/api/auth/**").permitAll()
                        // Internal/infra endpoints.
                        .requestMatchers(
                                "/actuator/**",
                                "/h2-console/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
