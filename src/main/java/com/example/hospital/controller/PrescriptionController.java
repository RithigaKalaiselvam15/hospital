package com.example.hospital.controller;

import com.example.hospital.dto.request.PrescriptionRequestDto;
import com.example.hospital.dto.response.PrescriptionResponseDto;
import com.example.hospital.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing prescriptions in the hospital system.
 * <p>
 * Provides endpoints to create a prescription, fetch prescriptions by ID,
 * retrieve all prescriptions, and filter prescriptions by patient or doctor.
 * </p>
 */

@Slf4j
@RestController
@RequestMapping("/api")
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
        return ResponseEntity.ok(prescriptionService.getPrescriptionById(id));
    }

    /**
     * Retrieve all prescriptions in the system.
     *
     * @return List of PrescriptionResponseDto with HTTP status 200 (OK)
     */

    @GetMapping("/prescriptions/all")
    public ResponseEntity<List<PrescriptionResponseDto>> getAllPrescriptions() {
        log.info("Get All Prescription API called");
        List<PrescriptionResponseDto> list = prescriptionService.getAllPrescriptions();
        log.info("Total prescriptions found:{}", list.size());
        return ResponseEntity.ok(list);
    }

    /**
     * Retrieve all prescriptions for a specific patient.
     *
     * @param patientId the patient ID
     * @return List of PrescriptionResponseDto for the patient with HTTP status 200 (OK)
     */

    @GetMapping("/prescription/patient/{patientId}")
    public ResponseEntity<List<PrescriptionResponseDto>> getPrescriptionByPatient(@PathVariable Long patientId) {
        log.info("Get  Prescription  by patient API called with patientId:{}", patientId);
        List<PrescriptionResponseDto> list = prescriptionService.getPrescriptionByPatient(patientId);
        log.info("Total prescriptions found for Patient{}:{}", patientId, list.size());
        return ResponseEntity.ok(list);
    }

    /**
     * Retrieve all prescriptions for a specific doctor.
     *
     * @param doctorId the doctor ID
     * @return List of PrescriptionResponseDto for the doctor with HTTP status 200 (OK)
     */

    @GetMapping("/prescription/doctor/{doctorId}")
    public ResponseEntity<List<PrescriptionResponseDto>> getPrescriptionByDoctor(@PathVariable Long doctorId) {
        log.info("Get Prescription  by doctor API called with doctorId:{}", doctorId);
        List<PrescriptionResponseDto> list = prescriptionService.getAllPrescriptionByDoctor(doctorId);
        log.info("Total prescriptions found for doctor{}:{}", doctorId, list.size());
        return ResponseEntity.ok(list);
    }
}
