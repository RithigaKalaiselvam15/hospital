package com.example.hospital.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * Data Transfer Object representing the response for a prescription.
 * <p>
 * Contains details of the prescription including patient and doctor information,
 * appointment, diagnosis, medicines, notes, and the date of prescription.
 * </p>
 */
@Data
@Builder
public class PrescriptionResponseDto {
    /**
     * Unique identifier for the prescription.
     */
    private Long id;
    /**
     * ID of the patient for whom the prescription is created.
     */
    private Long patientId;
    /**
     * Name of the patient.
     */
    private String patientName;
    /**
     * ID of the doctor who created the prescription.
     */

    private Long doctorId;
    /**
     * Name of the doctor.
     */
    private String doctorName;

    /**
     * Specialization of the doctor.
     */
    private String doctorSpecialization;
    /**
     * ID of the appointment associated with this prescription.
     */

    private Long appointmentId;
    /**
     * Diagnosis provided by the doctor.
     */

    private String diagnosis;
    /**
     * Medicines prescribed to the patient.
     */
    private String medicines;
    /**
     * Optional notes provided by the doctor.
     */
    private String notes;
    /**
     * Date when the prescription was created.
     */
    private LocalDate prescriptionDate;
}
