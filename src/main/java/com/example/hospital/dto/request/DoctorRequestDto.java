package com.example.hospital.dto.request;

import com.example.hospital.enums.DoctorStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

/**
 * Data Transfer Object for creating or updating a doctor.
 * <p>
 * For creation:
 * - status defaults to ACTIVE
 * - activeFrom defaults to today internally if not provided
 * - activeUntil is optional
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
    @NotBlank(message = "Email cannot be empty")
    private String email;

    /**
     * Contact phone number of the doctor.
     */
    @NotBlank(message = "Phone must not be blank")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phone;

    /**
     * Doctor's current status.
     * Ignored on creation, used only on update.
     */
    private DoctorStatus status;
}