package com.example.hospital.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

/**
 * Entity representing a Doctor in the hospital system.
 * <p>
 * Stores details of the doctor including name, specialization, email, and phone number.
 * </p>
 */
@Entity
@Data
public class Doctor {
    /**
     * Primary key for the Doctor entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Full name of the doctor.
     */
    private String name;
    /**
     * Field of specialization of the doctor.
     */
    private String specialization;
    /**
     * Email address of the doctor.
     */
    private String email;
    /**
     * Contact phone number of the doctor.
     */
    private String phone;
}

