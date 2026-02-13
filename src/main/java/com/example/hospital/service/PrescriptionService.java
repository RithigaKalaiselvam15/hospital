package com.example.hospital.service;

import com.example.hospital.dto.request.PrescriptionRequestDto;
import com.example.hospital.dto.response.PrescriptionResponseDto;

import java.util.List;

/**
 * Service interface for managing Prescriptions.
 * Provides methods to create, fetch, and retrieve prescriptions by patient or doctor.
 */
public interface PrescriptionService {
    /**
     * Create a new prescription.
     *
     * @param request PrescriptionRequestDto containing patientId, doctorId, appointmentId,
     *                diagnosis, medicines, and optional notes
     * @return PrescriptionResponseDto representing the created prescription
     */
    PrescriptionResponseDto createPrescription(PrescriptionRequestDto request);

    /**
     * Fetch a prescription by its ID.
     *
     * @param id ID of the prescription
     * @return PrescriptionResponseDto of the requested prescription
     */
    PrescriptionResponseDto getPrescriptionById(Long id);

    /**
     * Fetch all prescriptions in the system.
     *
     * @return List of PrescriptionResponseDto for all prescriptions
     */
    List<PrescriptionResponseDto> getAllPrescriptions();

    /**
     * Fetch all prescriptions for a specific patient.
     *
     * @param patientId ID of the patient
     * @return List of PrescriptionResponseDto for the given patient
     */
    List<PrescriptionResponseDto> getPrescriptionByPatient(Long patientId);

    /**
     * Fetch all prescriptions created by a specific doctor.
     *
     * @param doctorId ID of the doctor
     * @return List of PrescriptionResponseDto for the given doctor
     */
    List<PrescriptionResponseDto> getAllPrescriptionByDoctor(Long doctorId);

}
