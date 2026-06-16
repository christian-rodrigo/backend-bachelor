package com.example.backend.config;

import com.example.backend.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import java.util.Collections;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtService jwtService;

    public SecurityConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        // Development and API documentation
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/h2-console/**"
                        ).permitAll()

                        // Public reference information
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/universities/**",
                                "/api/courses/**",
                                "/api/learning-places/**"
                        ).permitAll()

                        // Public tutor discovery
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/tutors",
                                "/api/tutors/{id}"
                        ).permitAll()

                        // Current logged-in user
                        .requestMatchers(
                                "/api/auth/me"
                        ).authenticated()

                        // User and matching functions
                        .requestMatchers(
                                "/api/users/**",
                                "/api/discover/**"
                        ).authenticated()

                        // Direct-chat functions
                        .requestMatchers(
                                "/api/conversations/**",
                                "/api/messages/**"
                        ).authenticated()

                        // Tutor-profile management
                        .requestMatchers(
                                "/api/tutors/me",
                                "/api/tutors/me/**"
                        ).authenticated()

                        // Cohort functionality
                        .requestMatchers(
                                "/api/cohort-groups/**",
                                "/api/cohort-messages/**"
                        ).authenticated()

                        /*
                         * Temporary fallback.
                         * Later, denyAll() is safer because newly added
                         * endpoints do not become public accidentally.
                         */
                        .anyRequest().permitAll()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                jwtAuthenticationConverter()
                        ))
                );

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKey secretKey = jwtService.getSecretKey();
        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter((Jwt jwt) -> {
            String role = jwt.getClaimAsString("role");

            if (role == null || role.isBlank()) {
                return Collections.emptyList();
            }

            return List.of(
                    new SimpleGrantedAuthority("ROLE_" + role)
            );
        });

        return converter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}