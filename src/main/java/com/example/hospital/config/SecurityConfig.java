package com.example.hospital.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(auth -> auth

                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/h2-console/**").permitAll()


                        .requestMatchers("/Appointment-api/appointment/book").hasAnyRole("PATIENT", "ADMIN").requestMatchers("/Appointment-api/appointment/cancel/**").hasAnyRole("PATIENT", "ADMIN").requestMatchers("/Appointment-api/appointment/complete/**").hasAnyRole("DOCTOR", "ADMIN").requestMatchers("/Appointment-api/**").hasAnyRole("DOCTOR", "ADMIN")


                        .requestMatchers("/Bill-api/bill").hasAnyRole("DOCTOR", "ADMIN").requestMatchers("/Bill-api/**").hasAnyRole("PATIENT", "DOCTOR", "ADMIN")


                        .requestMatchers("/doctor-api/doctor/register").hasRole("ADMIN").requestMatchers("/doctor-api/doctor/update/**").hasRole("ADMIN").requestMatchers("/doctor-api/**").hasAnyRole("DOCTOR", "ADMIN")


                        .requestMatchers("/patient-api/patient/register").hasAnyRole("PATIENT", "ADMIN").requestMatchers("/patient-api/patient/update/**").hasAnyRole("PATIENT", "ADMIN").requestMatchers("/patient-api/**").hasAnyRole("DOCTOR", "ADMIN")

                        .requestMatchers("/prescription-api/prescription").hasAnyRole("DOCTOR", "ADMIN").requestMatchers("/prescription-api/prescription/doctor/**").hasAnyRole("DOCTOR", "ADMIN").requestMatchers("/prescription-api/**").hasAnyRole("PATIENT", "DOCTOR", "ADMIN")


                        .anyRequest().denyAll()).httpBasic(Customizer.withDefaults())

                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}