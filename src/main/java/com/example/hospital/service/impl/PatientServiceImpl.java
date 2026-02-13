package com.example.hospital.service.impl;

import com.example.hospital.dto.request.PatientRequestDto;
import com.example.hospital.dto.response.PatientResponseDto;
import com.example.hospital.entity.Patient;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;
import java.util.List;
;

/**
 * Implementation of PatientService.
 * <p>
 * Handles registration, retrieval, listing, and updating of patients.
 * Maps Patient entities to PatientResponseDto for API responses.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    /**
     * Registers a new patient.
     * @param request PatientRequestDto containing patient details
     * @return PatientResponseDto containing saved patient details
     */


    @Override
    public PatientResponseDto register(PatientRequestDto request) {
        log.info("Registering patient : {}", request.getName());

        Patient saved = patientRepository.save(toEntity(request));

        log.info("Patient registered with id : {}", saved.getId());
        return mapToResponse(saved);

    }

    /**
     * Fetches all patients.
     * @return list of PatientResponseDto
     */

    @Override
    public List<PatientResponseDto> findAll() {
        log.info("Fetching all patients");
        return patientRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch a patient by ID.
     * @param id patient ID
     * @return PatientResponseDto
     */

    @Override
    public PatientResponseDto findById(Long id) {
        log.info("Finding patient by id:{}", id);

        Patient patient = patientRepository.findById(id).orElseThrow(() -> {
            log.error("Patient not found with id : {}", id);
            return new ResourceNotFoundException("Patient not found with id :" + id);
        });

        return mapToResponse(patient);
    }

    /**
     * Updates an existing patient.
     * @param id      patient ID
     * @param request PatientRequestDto containing updated details
     * @return PatientResponseDto with updated details
     */
    @Override
    public PatientResponseDto modify(Long id, PatientRequestDto request) {
        log.info("Updating patient with id : {}", id);

        Patient patient = patientRepository.findById(id).orElseThrow(() -> {
            log.error("Patient not found with id : {}", id);
            return new ResourceNotFoundException("Patient not found with id :" + id);
        });

        patient.setName(request.getName());
        patient.setEmail(request.getEmail());
        patient.setPhone(request.getPhone());

        Patient updated = patientRepository.save(patient);

        log.info("Patient updated successfully with id : {}", id);

        return mapToResponse(updated);

    }

    /**
     * Maps Patient entity to PatientResponseDto.
     * @param patient Patient entity
     * @return PatientResponseDto
     */

    private PatientResponseDto mapToResponse(Patient patient) {
        return PatientResponseDto.builder().id(patient.getId()).name(patient.getName()).email(patient.getEmail()).phone(patient.getPhone()).build();
    }

    /**
     * Maps PatientRequestDto to Patient entity.
     * @param dto PatientRequestDto
     * @return Patient entity
     */

    private Patient toEntity(PatientRequestDto dto) {
        Patient patient = new Patient();
        patient.setName(dto.getName());
        patient.setEmail(dto.getEmail());
        patient.setPhone(dto.getPhone());
        return patient;
    }

}

