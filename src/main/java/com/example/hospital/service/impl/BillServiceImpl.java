package com.example.hospital.service.impl;

import com.example.hospital.dto.request.BillRequestDto;
import com.example.hospital.dto.response.BillResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Bill;
import com.example.hospital.entity.Patient;
import com.example.hospital.enums.AppointmentStatus;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.BillMapper;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.BillRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.PrescriptionRepository;
import com.example.hospital.service.BillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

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
    private final PrescriptionRepository prescriptionRepository;
    private final BillMapper billMapper;

    /**
     * Generates a new bill for a patient based on appointment and fees.
     *
     * @param request BillRequestDto containing patientId, appointmentId, consultationFee, medicineFee
     * @return BillResponseDto containing saved bill details
     */
    @Override
    @Transactional
    public BillResponseDto generateBill(BillRequestDto request) {
        log.info("Generate bill for patientId = {},appointment = {}", request.getPatientId(), request.getAppointmentId());
        Patient patient = patientRepository.findById(request.getPatientId()).orElseThrow(() -> {
            log.error("Patient not found with id={}", request.getPatientId());
            return new ResourceNotFoundException("Patient not found");
        });
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId()).orElseThrow(() -> {
            log.error("Appointment not found with id={}", request.getAppointmentId());
            return new ResourceNotFoundException("Appointment not found");
        });

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            log.error("Cannot generate bill: appointment id={} is cancelled", appointment.getId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot generate bill for a cancelled appointment");
        }

        if (!appointment.getPatient().getId().equals(request.getPatientId())) {
            log.error("Mismatch: Appointment id={} does not belong to patient id={}", appointment.getId(), request.getPatientId());
            throw new IllegalArgumentException("Appointment does not belong to this patient");
        }

        boolean prescriptionExists = prescriptionRepository.existsByAppointmentId(request.getAppointmentId());

        if (!prescriptionExists) {
            log.error("Cannot generate bill: No prescription found for appointment id={}", request.getAppointmentId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot generate bill without prescription");
        }

        boolean billExists = billRepository.existsByAppointmentId(request.getAppointmentId());
        if (billExists) {
            log.error("Cannot generate bill: Bill already exists for appointment id={}", request.getAppointmentId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bill already generated for this appointment");
        }
        if (request.getMedicineFee() == null) {
            log.warn("Medicine fee is null, defaulting to 0 for appointmentId={}", request.getAppointmentId());
        }

        double medicineFee = request.getMedicineFee() != null ? request.getMedicineFee() : 0;

        double totalAmount = request.getConsultationFee() + medicineFee;

        Bill bill = Bill.builder().patient(patient).appointment(appointment).consultationFee(request.getConsultationFee()).medicineFee(medicineFee).totalAmount(totalAmount).billDate(LocalDate.now()).build();
        Bill saved = billRepository.save(bill);
        log.info("Bill generated successfully with id={}", saved.getId());
        return billMapper.toDto(saved);
    }

    /**
     * Retrieves all bills for a specific patient.
     *
     * @param patientId the patient ID
     * @return list of BillResponseDto
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BillResponseDto> getBillsByPatient(Long patientId, int page, int size) {

        log.info("Fetching bills for patientId={}, page={}, size={}", patientId, page, size);

        return billRepository.findByPatientId(patientId, PageRequest.of(page, size)).map(billMapper::toDto);
    }


    /**
     * Fetch a bill by its ID.
     *
     * @param billId the bill ID
     * @return BillResponseDto
     */
    @Override
    @Transactional(readOnly = true)
    public BillResponseDto getBillById(Long billId) {
        log.info("Fetching bill with id={}", billId);

        Bill bill = billRepository.findById(billId).orElseThrow(() -> new ResourceNotFoundException("Bill not found with id " + billId));

        return billMapper.toDto(bill);
    }


}


