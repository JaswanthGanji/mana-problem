
package com.manaproblem.backend.config;

import com.manaproblem.backend.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public authentication APIs
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/users/register",
                    "/api/users/login"
                ).permitAll()

                // Super Admin APIs
                .requestMatchers("/api/users/admin/**")
                    .hasRole("SUPER_ADMIN")

                .requestMatchers("/api/users/citizens/**")
                    .hasRole("SUPER_ADMIN")

                .requestMatchers("/api/super-admin/dashboard/**")
                    .hasRole("SUPER_ADMIN")

                // Active departments
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/departments/active"
                ).authenticated()

                // Other Department APIs
                .requestMatchers("/api/departments/**")
                    .hasRole("SUPER_ADMIN")

                // Grievance creation
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/grievances"
                ).hasRole("CITIZEN")

                // Grievance reading
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/grievances/**"
                ).hasAnyRole("CITIZEN", "ADMIN", "SUPER_ADMIN")

                // Grievance updates
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/grievances/**"
                ).hasAnyRole("ADMIN", "SUPER_ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/grievances/**"
                ).hasAnyRole("ADMIN", "SUPER_ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/grievances/**"
                ).hasAnyRole("ADMIN", "SUPER_ADMIN")

                // Employee Dashboard
                .requestMatchers("/api/employee/**")
                    .hasRole("EMPLOYEE")

                // Admin Dashboard
                .requestMatchers("/api/admin/dashboard/**")
                    .hasAnyRole("ADMIN", "SUPER_ADMIN")

                // Audit Logs
                .requestMatchers("/api/audit-logs/**")
                    .hasAnyRole("ADMIN", "SUPER_ADMIN")

                // Service Request Admin APIs
                .requestMatchers("/api/service-requests/admin/**")
                    .hasRole("ADMIN")

                // Service Request Citizen APIs
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/service-requests"
                ).hasRole("CITIZEN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/service-requests/my",
                    "/api/service-requests/my/**"
                ).hasRole("CITIZEN")

                // Service Request Assignment
                .requestMatchers("/api/service-request-assignments/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers("/api/service-request-assignments/employee/**")
                    .hasRole("EMPLOYEE")

                // Service Request SLA
                .requestMatchers("/api/service-request-sla/admin/**")
                    .hasRole("ADMIN")

                // Service Catalog
                .requestMatchers("/api/service-catalog/admin/**")
                    .hasRole("ADMIN")

                // Service Request Documents
                .requestMatchers("/api/service-request-documents/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers("/api/service-request-documents/citizen/**")
                    .hasRole("CITIZEN")

                // Service Request Approval Workflow
                .requestMatchers("/api/service-request-approvals/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers("/api/service-request-approvals/employee/**")
                    .hasRole("EMPLOYEE")

                // Appeals
                .requestMatchers("/api/appeals/admin/**")
                    .hasAnyRole("ADMIN", "SUPER_ADMIN")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/appeals/**"
                ).hasRole("CITIZEN")

                // Feedback
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/feedback/**"
                ).hasRole("CITIZEN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/feedback/**"
                ).hasAnyRole("ADMIN", "SUPER_ADMIN")

                // Notifications
                .requestMatchers("/api/notifications/**")
                    .authenticated()

                // All remaining APIs
                .requestMatchers("/api/**").authenticated()

                .anyRequest().permitAll()
            )

            // Enable JWT authentication
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
