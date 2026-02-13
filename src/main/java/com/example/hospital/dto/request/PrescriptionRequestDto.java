package com.example.hospital.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object for creating a prescription.
 * <p>
 * Contains information required to create a prescription for a patient,
 * including patient ID, doctor ID, appointment ID, diagnosis, medicines, and optional notes.
 * </p>
 */
@Data
@Builder
public class PrescriptionRequestDto {
    /**
     * ID of the patient for whom the prescription is created.
     */
    @NotNull(message = "Patient ID is required")
    private Long patientId;
    /**
     * ID of the doctor who prescribed the medicines.
     */
    @NotNull(message = "Doctor ID is required")
    private Long doctorId;
    /**
     * ID of the appointment associated with this prescription.
     */
    @NotNull(message = "Appointment ID is required")
    private Long appointmentId;
    /**
     * Diagnosis for which the prescription is provided.
     */
    @NotBlank(message = "Diagnosis must not be blank")
    private String diagnosis;

    /**
     * Medicines prescribed for the patient.
     */
    @NotBlank(message = "Medicines must not be blank")
    private String medicines;
    /**
     * Optional notes from the doctor.
     */

    private String notes;
}
