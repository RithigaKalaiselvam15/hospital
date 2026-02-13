package com.example.hospital.controller;

import com.example.hospital.dto.request.PatientRequestDto;
import com.example.hospital.dto.response.PatientResponseDto;
import com.example.hospital.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing patient-related operations.
 * <p>
 * Provides endpoints to register a new patient, fetch patient details,
 * list all patients, and update patient information.
 * </p>
 */

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PatientController {

    private static final Logger log = LoggerFactory.getLogger(PatientController.class);
    private final PatientService patientService;

    /**
     * Register a new patient.
     *
     * @param request PatientRequestDto containing patient's name, age, contact details, etc.
     * @return PatientResponseDto of the created patient with HTTP status 201 (Created)
     */

    @PostMapping("/patient/register")
    public ResponseEntity<PatientResponseDto> registerPatient(@Valid @RequestBody PatientRequestDto request) {
        log.info("API call : Register patient");
        PatientResponseDto response = patientService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieve a list of all registered patients.
     *
     * @return List of PatientResponseDto with HTTP status 200 (OK)
     */

    @GetMapping("/patients/all")
    public ResponseEntity<List<PatientResponseDto>> getAllPatients() {
        log.info("API call : Get all patients ");
        return ResponseEntity.ok(patientService.findAll());
    }

    /**
     * Fetch a patient's details by ID.
     *
     * @param id the patient ID
     * @return PatientResponseDto for the requested patient with HTTP status 200 (OK)
     */

    @GetMapping("/patient/{id}")
    public ResponseEntity<PatientResponseDto> getPatientById(@PathVariable Long id) {
        log.info("Api call : get patient by id {}", id);
        return ResponseEntity.ok(patientService.findById(id));
    }

    /**
     * Update an existing patient's details by ID.
     *
     * @param id      the patient ID
     * @param request PatientRequestDto containing updated patient information
     * @return PatientResponseDto of the updated patient with HTTP status 200 (OK)
     */
    @PutMapping("/patient/update/{id}")

    public ResponseEntity<PatientResponseDto> updatePatient(@PathVariable Long id, @Valid @RequestBody PatientRequestDto request) {
        log.info("Api call : Update patient with id {}", id);
        return ResponseEntity.ok(patientService.modify(id, request));
    }


}
