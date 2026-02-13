package com.example.hospital.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configures security for the application using Spring Security.
 *
 * <p>
 * - Disables CSRF for REST APIs
 * - Allows public access to Swagger UI and H2 Console
 * - Secures all application APIs under /api/v1/** using HTTP Basic Authentication
 * - Denies access to all other endpoints
 * </p>
 */

@Configuration
public class SecurityConfig {

    /**
     * Defines security rules and authentication mechanism.
     *
     * @param http HttpSecurity configuration object
     * @return configured SecurityFilterChain
     * @throws Exception in case of configuration errors
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(auth -> auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html", "/h2-console/**").permitAll().requestMatchers("/api/**").authenticated().anyRequest().denyAll()).httpBasic(Customizer.withDefaults());

        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }
}
