package com.example.hospital.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Configures in-memory users for authentication.
 *
 * <p>
 * This class defines:
 * - Password encoding using BCrypt
 * - An in-memory ADMIN user for secure API access
 * </p>
 */
@Configuration
public class UserConfig {
    /**
     * Provides password encoder for hashing passwords.
     *
     * @return BCryptPasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Defines in-memory user details.
     *
     * <p>
     * Creates an ADMIN user who can access protected APIs.
     * </p>
     *
     * @param passwordEncoder encoder used to hash passwords
     * @return UserDetailsService with in-memory users
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User
                .withUsername("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }
}
