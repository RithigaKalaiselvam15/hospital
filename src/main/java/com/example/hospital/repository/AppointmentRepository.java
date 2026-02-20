package com.example.hospital.repository;

import com.example.hospital.entity.Appointment;
import com.example.hospital.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Repository interface for managing Appointment entities.
 * <p>
 * Provides methods to perform CRUD operations, as well as
 * custom queries for appointments by patient, status, and checking availability.
 * </p>
 */

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    /**
     * Fetches all appointments for a given patient.
     *
     * @param patientId the ID of the patient
     * @return a list of appointments associated with the patient
     */
    Page<Appointment> findByPatientId(Long patientId, Pageable pageable);

    /**
     * Fetches all appointments with a specific status.
     *
     * @param status the status of the appointment (e.g., "Scheduled", "Cancelled")
     * @return a list of appointments matching the given status
     */
    Page<Appointment> findByStatus(AppointmentStatus status, Pageable pageable);

    /**
     * Checks whether an appointment exists for a doctor at a specific date and time.
     * Useful for preventing double-booking.
     *
     * @param doctorId        the ID of the doctor
     * @param appointmentDate the date of the appointment
     * @param appointmentTime the time of the appointment
     * @return true if an appointment exists, false otherwise
     */
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTime(Long doctorId, LocalDate appointmentDate, LocalTime appointmentTime);

    boolean existsByPatientIdAndAppointmentDateAndAppointmentTime(
            Long patientId,
            LocalDate appointmentDate,
            LocalTime appointmentTime
    );
}

