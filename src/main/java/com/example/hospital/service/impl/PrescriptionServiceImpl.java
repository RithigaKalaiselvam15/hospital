package com.example.hospital.service.impl;

import com.example.hospital.dto.request.PrescriptionRequestDto;
import com.example.hospital.dto.response.PrescriptionResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.Prescription;
import com.example.hospital.enums.AppointmentStatus;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.PrescriptionMapper;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.PrescriptionRepository;
import com.example.hospital.service.PrescriptionService;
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
 * Implementation of PrescriptionService.
 * <p>
 * Handles creation, retrieval, and listing of prescriptions.
 * Maps Prescription entities to PrescriptionResponseDto for API responses.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor

public class PrescriptionServiceImpl implements PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionMapper prescriptionMapper;

    /**
     * Creates a new prescription for a given patient, doctor, and appointment.
     *
     * @param request PrescriptionRequestDto containing prescription details
     * @return PrescriptionResponseDto containing saved prescription
     */
    @Override
    @Transactional
    public PrescriptionResponseDto createPrescription(PrescriptionRequestDto request) {
        log.info("Creating prescription -> patientId= {} ,doctorId={},appointmentId={}", request.getPatientId(), request.getDoctorId(), request.getAppointmentId());
        Patient patient = patientRepository.findById(request.getPatientId()).orElseThrow(() -> {
            log.error("Patient not found with id={}", request.getPatientId());
            return new ResourceNotFoundException("Patient not found with id " + request.getPatientId());
        });
        Doctor doctor = doctorRepository.findById(request.getDoctorId()).orElseThrow(() -> {
            log.error("Doctor not found with id={}", request.getDoctorId());
            return new ResourceNotFoundException("Doctor not found with id " + request.getDoctorId());
        });
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId()).orElseThrow(() -> {
            log.error("Appointment not found with id={}", request.getAppointmentId());
            return new ResourceNotFoundException("Appointment not found with id " + request.getAppointmentId());
        });

        if (!appointment.getPatient().getId().equals(request.getPatientId())) {
            log.error("Mismatch: Appointment id={} does not belong to patient id={}", appointment.getId(), request.getPatientId());
            throw new IllegalArgumentException("Invalid patient: This appointment does not belong to the given patient");
        }

        if (!appointment.getDoctor().getId().equals(request.getDoctorId())) {
            log.error("Mismatch: Appointment id={} does not belong to doctor id={}", appointment.getId(), request.getDoctorId());
            throw new IllegalArgumentException("Invalid doctor: This appointment does not belong to the given doctor");
        }
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            log.error("Cannot create prescription: appointment id={} is not completed", appointment.getId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prescription can only be generated for completed appointments");
        }

        boolean prescriptionExists = prescriptionRepository.existsByAppointmentId(request.getAppointmentId());

        if (prescriptionExists) {
            log.error("Prescription already exists for appointment id={}", request.getAppointmentId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prescription already exists for this appointment");
        }

        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setAppointment(appointment);
        prescription.setDiagnosis(request.getDiagnosis());
        prescription.setMedicines(request.getMedicines());
        prescription.setNotes(request.getNotes());
        prescription.setPrescriptionDate(LocalDate.now());

        Prescription saved = prescriptionRepository.save(prescription);
        log.info("Prescription created successfully with id = {}", saved.getId());
        return prescriptionMapper.toDto(saved);
    }

    /**
     * Fetch a prescription by its ID.
     *
     * @param id prescription ID
     * @return PrescriptionResponseDto
     */
    @Override
    @Transactional(readOnly = true)
    public PrescriptionResponseDto getPrescriptionById(Long id) {
        log.info("Fetching prescriptions with id ={}", id);
        Prescription prescription = prescriptionRepository.findById(id).orElseThrow(() -> {
            log.error("Prescription not found with id={}", id);
            return new ResourceNotFoundException("Prescription not found with id " + id);
        });
        return prescriptionMapper.toDto(prescription);

    }

    /**
     * Fetch all prescriptions in the system.
     *
     * @return list of PrescriptionResponseDto
     */
    @Override
    @Transactional(readOnly = true)
    public Page<PrescriptionResponseDto> getAllPrescriptions(int page, int size) {
        return prescriptionRepository.findAll(PageRequest.of(page, size)).map(prescriptionMapper::toDto);
    }


    /**
     * Fetch all prescriptions for a specific patient.
     *
     * @param patientId patient ID
     * @return list of PrescriptionResponseDto
     */
    @Override
    @Transactional(readOnly = true)
    public Page<PrescriptionResponseDto> getPrescriptionByPatient(Long patientId, int page, int size) {
        return prescriptionRepository.findByPatientId(patientId, PageRequest.of(page, size)).map(prescriptionMapper::toDto);
    }


    /**
     * Fetch all prescriptions created by a specific doctor.
     *
     * @param doctorId doctor ID
     * @return list of PrescriptionResponseDto
     */
    @Override
    @Transactional(readOnly = true)
    public Page<PrescriptionResponseDto> getAllPrescriptionByDoctor(Long doctorId, int page, int size) {
        return prescriptionRepository.findByDoctorId(doctorId, PageRequest.of(page, size)).map(prescriptionMapper::toDto);
    }

}

