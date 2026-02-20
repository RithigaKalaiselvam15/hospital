package com.example.hospital.controller;

import com.example.hospital.dto.request.DoctorRequestDto;
import com.example.hospital.dto.response.DoctorResponseDto;
import com.example.hospital.enums.DoctorStatus;
import com.example.hospital.service.DoctorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for managing doctor-related operations.
 * <p>
 * Provides endpoints to register a new doctor, fetch doctor details,
 * list all doctors, and update doctor information.
 * </p>
 */

@RestController
@RequestMapping("/doctor-api")
@RequiredArgsConstructor
@Slf4j
public class DoctorController {

    private final DoctorService doctorService;

    /**
     * Register a new doctor in the system.
     *
     * @param requestDTO DoctorRequestDto containing doctor's name, specialization, email, etc.
     * @return DoctorResponseDto of the created doctor with HTTP status 201 (Created)
     */

    @PostMapping("/doctor/register")

    public ResponseEntity<DoctorResponseDto> registerDoctor(@Valid @RequestBody DoctorRequestDto requestDTO) {
        log.info("API CALL -> Register Doctor: {}", requestDTO.getEmail());

        DoctorResponseDto response = doctorService.registerDoctor(requestDTO);
        log.info("Doctor registered successfully with id={}", response.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Fetch a doctor's details by ID.
     *
     * @param id the doctor ID
     * @return DoctorResponseDto for the requested doctor with HTTP status 200 (OK)
     */

    @GetMapping("/doctor/{id}")
    public ResponseEntity<DoctorResponseDto> getDoctorById(@PathVariable Long id) {
        log.info("API CALL -> Get Doctor by id={}", id);
        DoctorResponseDto response = doctorService.getDoctorById(id);
        log.info("Doctor fetched successfully id={}", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieve a list of all registered doctors.
     *
     * @return List of DoctorResponseDto with HTTP status 200 (OK)
     */

    @GetMapping("/doctors")
    public ResponseEntity<Page<DoctorResponseDto>> getAllDoctors(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        log.info("API CALL -> Get Doctors page={}, size={}", page, size);

        Page<DoctorResponseDto> doctors = doctorService.getAllDoctors(page, size);

        log.info("Total doctors found in page={}", doctors.getNumberOfElements());
        return ResponseEntity.ok(doctors);
    }

    /**
     * Update an existing doctor's details by ID.
     *
     * @param id         the doctor ID
     * @param requestDTO DoctorRequestDto containing updated information
     * @return DoctorResponseDto of the updated doctor with HTTP status 200 (OK)
     */

    @PutMapping("/doctor/update/{id}")
    public ResponseEntity<DoctorResponseDto> updateDoctor(@PathVariable Long id, @Valid @RequestBody DoctorRequestDto requestDTO) {
        log.info("API CALL -> Update Doctor id={}", id);

        DoctorResponseDto response = doctorService.updateDoctor(id, requestDTO);
        log.info("Doctor updated successfully id={}", id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/doctor/{id}/status")
    public ResponseEntity<DoctorResponseDto> updateDoctorStatus(@PathVariable Long id, @RequestParam DoctorStatus status) {

        DoctorResponseDto response = doctorService.updateDoctorStatus(id, status);
        return ResponseEntity.ok(response);
    }


}
