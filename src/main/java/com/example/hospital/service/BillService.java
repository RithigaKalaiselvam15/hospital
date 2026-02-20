package com.example.hospital.service;

import com.example.hospital.dto.request.BillRequestDto;
import com.example.hospital.dto.response.BillResponseDto;
import org.springframework.data.domain.Page;

/**
 * Service interface for managing Bills.
 * Provides methods to generate bills and fetch bill information.
 */


public interface BillService {
    /**
     * Generate a new bill for a patient based on an appointment and fees.
     *
     * @param request BillRequestDto containing patientId, appointmentId, consultationFee, and medicineFee
     * @return BillResponseDto representing the generated bill
     */
    BillResponseDto generateBill(BillRequestDto request);

    /**
     * Fetch all bills for a specific patient.
     *
     * @param patientId ID of the patient
     * @return List of BillResponseDto for the patient
     */
    Page<BillResponseDto> getBillsByPatient(Long patientId, int page, int size);

    /**
     * Fetch a bill by its ID.
     *
     * @param billId ID of the bill
     * @return BillResponseDto of the requested bill
     */
    BillResponseDto getBillById(Long billId);

}
