package com.example.hospital.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Data Transfer Object representing the response for an appointment.
 * <p>
 * Contains details of the appointment, patient, doctor, date, time, and status.
 * </p>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentResponseDto {
    /**
     * Unique identifier for the appointment.
     */
    private Long id;

    /**
     * ID of the patient for the appointment.
     */
    private Long patientId;
    /**
     * Name of the patient.
     */
    private String patientName;
    /**
     * ID of the doctor for the appointment.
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
     * Date of the appointment.
     */

    private LocalDate appointmentDate;

    /**
     * Time of the appointment.
     */
    private LocalTime appointmentTime;
    /**
     * Status of the appointment (e.g., Scheduled, Cancelled, Completed).
     */
    private String status;
}
