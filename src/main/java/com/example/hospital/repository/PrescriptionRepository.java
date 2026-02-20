package com.example.hospital.repository;

import com.example.hospital.entity.Prescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing Prescription entities.
 * <p>
 * Provides standard CRUD operations and custom queries to fetch
 * prescriptions by patient, doctor, or appointment.
 * </p>
 */

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    /**
     * Fetches all prescriptions associated with a specific patient.
     *
     * @param patientId the ID of the patient
     * @return a list of prescriptions for the given patient
     */
    Page<Prescription> findByPatientId(Long patientId, Pageable pageable);

    Page<Prescription> findByDoctorId(Long doctorId, Pageable pageable);

    boolean existsByAppointmentId(Long appointmentId);

}
