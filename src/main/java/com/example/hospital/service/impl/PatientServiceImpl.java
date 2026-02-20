package com.example.hospital.service.impl;

import com.example.hospital.dto.request.PatientRequestDto;
import com.example.hospital.dto.response.PatientResponseDto;
import com.example.hospital.entity.Patient;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.PatientMapper;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final PatientMapper patientMapper;

    /**
     * Registers a new patient.
     *
     * @param request PatientRequestDto containing patient details
     * @return PatientResponseDto containing saved patient details
     */


    @Override
    @Transactional
    public PatientResponseDto register(PatientRequestDto request) {
        log.info("Registering patient : {}", request.getName());

        boolean exists = patientRepository.existsByEmail(request.getEmail());
        if (exists) {
            log.error("Duplicate email detected: {}", request.getEmail());
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }
        Patient patient = patientMapper.toEntity(request);
        Patient saved = patientRepository.save(patient);

        log.info("Patient registered successfully with id : {}", saved.getId());
        return patientMapper.toDto(saved);


    }

    /**
     * Fetches all patients.
     *
     * @return list of PatientResponseDto
     */

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResponseDto> findAll(int page, int size) {
        log.info("Fetching patients with pagination, page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return patientRepository.findAll(pageable).map(patientMapper::toDto);
    }

    /**
     * Fetch a patient by ID.
     *
     * @param id patient ID
     * @return PatientResponseDto
     */

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDto findById(Long id) {
        log.info("Finding patient by id:{}", id);

        Patient patient = patientRepository.findById(id).orElseThrow(() -> {
            log.error("Patient not found with id : {}", id);
            return new ResourceNotFoundException("Patient not found with id :" + id);
        });

        return patientMapper.toDto(patient);
    }

    /**
     * Updates an existing patient.
     *
     * @param id      patient ID
     * @param request PatientRequestDto containing updated details
     * @return PatientResponseDto with updated details
     */
    @Override
    @Transactional
    public PatientResponseDto modify(Long id, PatientRequestDto request) {
        log.info("Updating patient with id : {}", id);
        Patient patient = patientRepository.findById(id).orElseThrow(() -> {
            log.error("Patient not found with id : {}", id);
            return new ResourceNotFoundException("Patient not found with id :" + id);
        });

        boolean exists = patientRepository.existsByEmailAndIdNot(request.getEmail(), id);
        if (exists) {
            log.error("Duplicate email detected for another patient: {}", request.getEmail());
            throw new IllegalArgumentException("Email already exists for another patient: " + request.getEmail());
        }


        patientMapper.updatePatientFromDto(request, patient);

        Patient updated = patientRepository.save(patient);

        log.info("Patient updated successfully with id : {}", id);

        return patientMapper.toDto(updated);

    }


}

