package com.example.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entity representing a Prescription in the hospital system.
 * <p>
 * Stores details about the prescription including patient, doctor, appointment,
 * diagnosis, medicines, optional notes, and prescription date.
 * </p>
 */
@Entity
@Getter
@Setter
public class Prescription {
    /**
     * Primary key for the Prescription entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * Patient associated with the prescription.
     */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
    /**
     * Doctor who created the prescription.
     */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;
    /**
     * Appointment associated with this prescription.
     */

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;
    /**
     * Diagnosis provided by the doctor.
     */

    private String diagnosis;
    /**
     * Medicines prescribed to the patient.
     * <p>
     * Length set to 1000 to allow detailed prescription information.
     * </p>
     */
    @Column(length = 1000)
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
