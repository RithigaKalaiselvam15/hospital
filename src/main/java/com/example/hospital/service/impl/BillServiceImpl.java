package com.example.hospital.service.impl;

import com.example.hospital.dto.request.BillRequestDto;
import com.example.hospital.dto.response.BillResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Bill;
import com.example.hospital.entity.Patient;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.BillRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.BillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of BillService.
 * <p>
 * Handles bill generation and retrieval.
 * Maps Bill entities to BillResponseDto for API responses.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {
    private final BillRepository billRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    /**
     * Generates a new bill for a patient based on appointment and fees.
     * @param request BillRequestDto containing patientId, appointmentId, consultationFee, medicineFee
     * @return BillResponseDto containing saved bill details
     */
    @Override
    public BillResponseDto generateBill(BillRequestDto request) {
        log.info("Generate bill for patientId = {},appointment = {}", request.getPatientId(), request.getAppointmentId());
        Patient patient = patientRepository.findById(request.getPatientId()).orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId()).orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getPatient().getId().equals(request.getPatientId())) {
            throw new IllegalArgumentException("Appointment does not belong to this patient");
        }
        double medicineFee = request.getMedicineFee() != null ? request.getMedicineFee() : 0;

        double totalAmount = request.getConsultationFee() + medicineFee;
        Bill bill = Bill.builder().patient(patient).appointment(appointment).consultationFee(request.getConsultationFee()).medicineFee(medicineFee).totalAmount(totalAmount).billDate(LocalDate.now()).build();
        Bill saved = billRepository.save(bill);
        log.info("Bill generated successfully with id={}", saved.getId());
        return mapToResponse(saved);
    }

    /**
     * Retrieves all bills for a specific patient.
     * @param patientId the patient ID
     * @return list of BillResponseDto
     */
    @Override
    public List<BillResponseDto> getBillsByPatient(Long patientId) {
        log.info("Fetching bills for patientId={}", patientId);
        return billRepository.findByPatientId(patientId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch a bill by its ID.
     * @param billId the bill ID
     * @return BillResponseDto
     */
    @Override
    public BillResponseDto getBillById(Long billId) {
        log.info("Fetching bill with id={}", billId);

        Bill bill = billRepository.findById(billId).orElseThrow(() -> new ResourceNotFoundException("Bill not found with id " + billId));

        return mapToResponse(bill);
    }

    /**
     * Maps a Bill entity to BillResponseDto.
     * @param bill the Bill entity
     * @return BillResponseDto
     */
    private BillResponseDto mapToResponse(Bill bill) {
        return BillResponseDto.builder().id(bill.getId()).patientId(bill.getPatient().getId()).patientName(bill.getPatient().getName()).appointmentId(bill.getAppointment().getId()).consultationFee(bill.getConsultationFee()).medicineFee(bill.getMedicineFee()).totalAmount(bill.getTotalAmount()).billDate(bill.getBillDate()).build();
    }

}


