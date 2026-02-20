package com.example.hospital.entity;

import com.example.hospital.enums.AppointmentStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entity representing an Appointment in the hospital system.
 * <p>
 * Stores details about the appointment including the patient, doctor, date, time, status,
 * and redundant fields for patient and doctor names/specialization to simplify DTO mapping.
 * </p>
 */
@Entity
@Getter
@Setter
public class Appointment {
    /**
     * Primary key for the Appointment entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * Patient associated with the appointment.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
    /**
     * Doctor associated with the appointment.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;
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
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    @Column(name = "patient_name")
    /**
     * Redundant field to store patient's name for faster DTO mapping.
     */ private String patientName;
    @Column(name = "doctor_name")
    /**
     * Redundant field to store doctor's name for faster DTO mapping.
     */ private String doctorName;
    @Column(name = "doctor_specialization")
    /**
     * Redundant field to store doctor's specialization for faster DTO mapping.
     */ private String doctorSpecialization;

}

