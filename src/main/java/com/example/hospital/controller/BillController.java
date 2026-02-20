package com.example.hospital.controller;

import com.example.hospital.dto.request.BillRequestDto;
import com.example.hospital.dto.response.BillResponseDto;
import com.example.hospital.service.BillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * Controller for managing patient bills.
 * <p>
 * Provides endpoints to generate bills, retrieve bills by patient,
 * and retrieve individual bills by their ID.
 * </p>
 */

@Slf4j
@RestController
@RequestMapping("/Bill-api")
@RequiredArgsConstructor
public class BillController {
    private final BillService billService;

    /**
     * Generate a bill for a patient based on appointment details.
     *
     * @param request BillRequestDto containing patientId, appointmentId, and billing details
     * @return BillResponseDto of the generated bill with HTTP status 201 (Created)
     */

    @PostMapping("/bill")
    public ResponseEntity<BillResponseDto> generateBill(@Valid @RequestBody BillRequestDto request) {
        log.info("API Call : Generate Bill -> patientId={},appointmentId={}", request.getPatientId(), request.getAppointmentId());
        BillResponseDto response = billService.generateBill(request);
        log.info("Bill generated successfully with id={}", response.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieve all bills associated with a specific patient.
     *
     * @param patientId the patient ID
     * @return List of BillResponseDto for the patient with HTTP status 200 (OK)
     */


    @GetMapping("/bill/patient/{patientId}")
    public ResponseEntity<Page<BillResponseDto>> getBillsByPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("API Call : Get Bills by patientId={}, page={}, size={}", patientId, page, size);

        Page<BillResponseDto> bills =
                billService.getBillsByPatient(patientId, page, size);

        return ResponseEntity.ok(bills);
    }


    /**
     * Retrieve a specific bill by its ID.
     *
     * @param billId the bill ID
     * @return BillResponseDto for the requested bill with HTTP status 200 (OK)
     */
    @GetMapping("/bill/{billId}")
    public ResponseEntity<BillResponseDto> getBillById(@PathVariable Long billId) {
        log.info("API Call : Get Bills by id ={}", billId);
        BillResponseDto bill = billService.getBillById(billId);
        return ResponseEntity.ok(bill);
    }
}
