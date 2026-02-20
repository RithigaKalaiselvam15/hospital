package com.example.hospital.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class UserConfig {


    @Value("${app.security.admin.username}")
    private String adminUsername;

    @Value("${app.security.admin.password}")
    private String adminPassword;

    @Value("${app.security.doctor.username}")
    private String doctorUsername;

    @Value("${app.security.doctor.password}")
    private String doctorPassword;

    @Value("${app.security.patient.username}")
    private String patientUsername;

    @Value("${app.security.patient.password}")
    private String patientPassword;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {

        // Admin user
        UserDetails admin = User.withUsername(adminUsername).password(passwordEncoder.encode(adminPassword)).roles("ADMIN").build();

        // Doctor user
        UserDetails doctor = User.withUsername(doctorUsername).password(passwordEncoder.encode(doctorPassword)).roles("DOCTOR").build();

        // Patient user
        UserDetails patient = User.withUsername(patientUsername).password(passwordEncoder.encode(patientPassword)).roles("PATIENT").build();

        return new InMemoryUserDetailsManager(admin, doctor, patient);
    }
}