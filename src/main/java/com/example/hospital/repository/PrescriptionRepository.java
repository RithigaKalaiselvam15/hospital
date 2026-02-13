package com.example.hospital.repository;

import com.example.hospital.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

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
     * @param patientId the ID of the patient
     * @return a list of prescriptions for the given patient
     */
    List<Prescription> findByPatientId(Long patientId);

    List<Prescription> findByDoctorId(Long DoctorId);
}
