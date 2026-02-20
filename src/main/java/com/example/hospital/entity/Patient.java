package com.example.hospital.entity;

import jakarta.persistence.*;
import lombok.Data;


/**
 * Entity representing a Patient in the hospital system.
 * <p>
 * Stores details of the patient including name, email, and phone number.
 * </p>
 */

@Entity
@Data
public class Patient {
    /**
     * Primary key for the Patient entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
    /**
     * Full name of the patient.
     */
    private String name;
    /**
     * Email address of the patient.
     */
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    /**
     * Contact phone number of the patient.
     */
    private String phone;


}
