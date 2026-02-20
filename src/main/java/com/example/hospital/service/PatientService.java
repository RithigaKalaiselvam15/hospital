package com.example.hospital.service;

import com.example.hospital.dto.request.PatientRequestDto;
import com.example.hospital.dto.response.PatientResponseDto;
import org.springframework.data.domain.Page;


/**
 * Service interface for managing Patients.
 * Provides methods to register, fetch, and update patient details.
 */
public interface PatientService {
    /**
     * Register a new patient in the system.
     *
     * @param dto PatientRequestDto containing name, email, and phone
     * @return PatientResponseDto representing the registered patient
     */
    PatientResponseDto register(PatientRequestDto dto);

    /**
     * Fetch all patients in the system.
     *
     * @return List of PatientResponseDto for all patients
     */

    Page<PatientResponseDto> findAll(int page, int size);

    /**
     * Fetch a patient by their ID.
     *
     * @param id ID of the patient
     * @return PatientResponseDto of the requested patient
     */
    PatientResponseDto findById(Long id);

    /**
     * Update the details of an existing patient.
     *
     * @param id      ID of the patient to update
     * @param request PatientRequestDto containing updated patient information
     * @return PatientResponseDto of the updated patient
     */
    PatientResponseDto modify(Long id, PatientRequestDto request);

}


