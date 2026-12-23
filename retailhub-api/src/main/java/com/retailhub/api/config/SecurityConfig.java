
package com.retailhub.api.config;

import com.retailhub.api.exception.ApiErrorResponseWriter;
import com.retailhub.api.security.JwtAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            ApiErrorResponseWriter apiErrorResponseWriter
    ) throws Exception {
        http
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth

                        // Public endpoints
                        .requestMatchers(
                                "/api/v1/health",
                                "/api/v1/application/info"
                        ).permitAll()

                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh"
                        ).permitAll()

                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/health/**",
                                "/actuator/info",
                                "/actuator/metrics",
                                "/actuator/metrics/**"
                        ).permitAll()

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Product authorization
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/products",
                                "/api/v1/products/**"
                        ).hasAnyRole("STAFF", "MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.HEAD,
                                "/api/v1/products",
                                "/api/v1/products/**"
                        ).hasAnyRole("STAFF", "MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/products",
                                "/api/v1/products/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/products",
                                "/api/v1/products/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/products",
                                "/api/v1/products/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/products",
                                "/api/v1/products/**"
                        ).hasRole("ADMIN")

                        // Deny unsupported Product HTTP methods
                        .requestMatchers(
                                "/api/v1/products",
                                "/api/v1/products/**"
                        ).denyAll()

                        // Category authorization
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/categories",
                                "/api/v1/categories/**"
                        ).hasAnyRole("STAFF", "MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.HEAD,
                                "/api/v1/categories",
                                "/api/v1/categories/**"
                        ).hasAnyRole("STAFF", "MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/categories",
                                "/api/v1/categories/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/categories",
                                "/api/v1/categories/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/categories",
                                "/api/v1/categories/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/categories",
                                "/api/v1/categories/**"
                        ).hasRole("ADMIN")

                        // Deny unsupported Category HTTP methods
                        .requestMatchers(
                                "/api/v1/categories",
                                "/api/v1/categories/**"
                        ).denyAll()

                        // Test-only endpoints
                        .requestMatchers(
                                "/api/v1/test-exceptions/**",
                                "/api/v1/test-products",
                                "/api/v1/validation",
                                "/api/v1/not-found"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/inventory/**",
                                "/api/v1/stock-movements/**"
                        ).hasAnyRole("STAFF", "MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/stock-movements/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/orders/**"
                        ).hasAnyRole("STAFF", "MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/orders/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/orders/**"
                        ).hasAnyRole("MANAGER", "ADMIN")

                        // All remaining endpoints require authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                apiErrorResponseWriter.write(
                                        request,
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        "Authentication is required"
                                )
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                apiErrorResponseWriter.write(
                                        request,
                                        response,
                                        HttpStatus.FORBIDDEN,
                                        "You do not have permission to access this resource"
                                )
                        )
                );

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter
    ) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);
        return registration;
    }
}
