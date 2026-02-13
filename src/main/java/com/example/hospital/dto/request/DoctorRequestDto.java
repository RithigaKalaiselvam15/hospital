package com.example.hospital.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data Transfer Object for creating or updating a doctor.
 * <p>
 * Contains information about the doctor's name, specialization, email, and phone number.
 * </p>
 */
@Data
public class DoctorRequestDto {
    /**
     * Full name of the doctor.
     */
    @NotBlank(message = "Name must not be blank")
    private String name;
    /**
     * Doctor's field of specialization.
     */
    @NotBlank(message = "Specialization must not be blank")
    private String specialization;
    /**
     * Email address of the doctor.
     */
    @Email(message = "Email must be valid")
    private String email;
    /**
     * Contact phone number of the doctor.
     */
    @NotBlank(message = "Phone must not be blank")
    private String phone;

}
