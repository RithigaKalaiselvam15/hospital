package com.example.hospital.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the response for a patient.
 * <p>
 * Contains details of the patient including ID, name, email, and phone number.
 * </p>
 */
@Data
@Builder
public class PatientResponseDto {
    /**
     * Unique identifier for the patient.
     */
    private Long id;
    /**
     * Full name of the patient.
     */
    private String name;
    /**
     * Email address of the patient.
     */
    private String email;
    /**
     * Contact phone number of the patient.
     */
    private String phone;

}
