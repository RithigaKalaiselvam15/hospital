package com.example.hospital.controller;

import com.example.hospital.dto.request.PrescriptionRequestDto;
import com.example.hospital.dto.response.PrescriptionResponseDto;
import com.example.hospital.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * Controller for managing prescriptions in the hospital system.
 * <p>
 * Provides endpoints to create a prescription, fetch prescriptions by ID,
 * retrieve all prescriptions, and filter prescriptions by patient or doctor.
 * </p>
 */

@Slf4j
@RestController
@RequestMapping("/prescription-api")
@RequiredArgsConstructor
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    /**
     * Create a new prescription.
     *
     * @param request PrescriptionRequestDto containing patientId, doctorId, medicines, and instructions
     * @return PrescriptionResponseDto of the created prescription with HTTP status 201 (Created)
     */

    @PostMapping("/prescription")
    public ResponseEntity<PrescriptionResponseDto> createPrescription(@Valid @RequestBody PrescriptionRequestDto request) {
        log.info("Create Prescription API called with data : {}", request);
        PrescriptionResponseDto response = prescriptionService.createPrescription(request);
        log.info("Prescription Created successfully with id : {}", response.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieve a prescription by its ID.
     *
     * @param id the prescription ID
     * @return PrescriptionResponseDto for the requested prescription with HTTP status 200 (OK)
     */
    @GetMapping("/prescription/{id}")
    public ResponseEntity<PrescriptionResponseDto> getPrescription(@PathVariable Long id) {
        log.info("Get Prescription API called with id :{}", id);
        PrescriptionResponseDto response = prescriptionService.getPrescriptionById(id);
        log.info("Prescription fetched successfully with id : {}", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieve all prescriptions in the system.
     *
     * @return List of PrescriptionResponseDto with HTTP status 200 (OK)
     */

    @GetMapping("/prescriptions/all")
    public ResponseEntity<Page<PrescriptionResponseDto>> getAllPrescriptions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        Page<PrescriptionResponseDto> prescriptions = prescriptionService.getAllPrescriptions(page, size);
        return ResponseEntity.ok(prescriptions);
    }

    /**
     * Retrieve all prescriptions for a specific patient.
     *
     * @param patientId the patient ID
     * @return List of PrescriptionResponseDto for the patient with HTTP status 200 (OK)
     */

    @GetMapping("/prescription/patient/{patientId}")
    public ResponseEntity<Page<PrescriptionResponseDto>> getPrescriptionByPatient(@PathVariable Long patientId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        Page<PrescriptionResponseDto> prescriptions = prescriptionService.getPrescriptionByPatient(patientId, page, size);
        return ResponseEntity.ok(prescriptions);
    }

    /**
     * Retrieve all prescriptions for a specific doctor.
     *
     * @param doctorId the doctor ID
     * @return List of PrescriptionResponseDto for the doctor with HTTP status 200 (OK)
     */

    @GetMapping("/prescription/doctor/{doctorId}")
    public ResponseEntity<Page<PrescriptionResponseDto>> getPrescriptionByDoctor(@PathVariable Long doctorId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        Page<PrescriptionResponseDto> prescriptions = prescriptionService.getAllPrescriptionByDoctor(doctorId, page, size);
        return ResponseEntity.ok(prescriptions);
    }
}
