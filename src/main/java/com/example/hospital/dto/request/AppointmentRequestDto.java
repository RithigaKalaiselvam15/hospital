package com.example.hospital.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Data Transfer Object for creating an appointment.
 * <p>
 * Contains information required to schedule an appointment for a patient with a doctor,
 * including patient ID, doctor ID, appointment date, and appointment time.
 * </p>
 */

@Data
public class AppointmentRequestDto {
    /**
     * ID of the patient for whom the appointment is being scheduled.
     */
    @NotNull(message = "Patient ID is required")
    private Long patientId;

    /**
     * ID of the doctor with whom the appointment is being scheduled.
     */

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;
    /**
     * Date of the appointment.
     */
    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date must be today or future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate appointmentDate;
    /**
     * Time of the appointment.
     */

    @NotNull(message = "Appointment time is required")
    @JsonFormat(pattern = "HH:mm:ss")
    @Schema(example = "10:30:00")
    private LocalTime appointmentTime;


}
