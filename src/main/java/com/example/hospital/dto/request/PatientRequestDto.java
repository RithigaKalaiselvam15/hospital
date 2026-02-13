package com.example.hospital.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object for creating or updating a patient.
 * <p>
 * Contains information about the patient's name, email, and phone number.
 * </p>
 */
@Getter
@Setter
public class PatientRequestDto {
    /**
     * Full name of the patient.
     */
    @NotBlank(message = "Name must not be blank")
    private String name;
    /**
     * Email address of the patient.
     */

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email must not be blank")
    private String email;
    /**
     * Contact phone number of the patient.
     */

    @NotBlank(message = "Phone must not be blank")
    private String phone;
}
