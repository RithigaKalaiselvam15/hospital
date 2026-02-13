package com.example.hospital.service.impl;

import com.example.hospital.dto.request.PrescriptionRequestDto;
import com.example.hospital.dto.response.PrescriptionResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.Prescription;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.PrescriptionRepository;
import com.example.hospital.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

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

    /**
     * Creates a new prescription for a given patient, doctor, and appointment.
     * @param request PrescriptionRequestDto containing prescription details
     * @return PrescriptionResponseDto containing saved prescription
     */
    @Override
    public PrescriptionResponseDto createPrescription(PrescriptionRequestDto request) {
        log.info("Creating prescription -> patientId= {} ,doctorId={},appointmentId={}", request.getPatientId(), request.getDoctorId(), request.getAppointmentId());
        Patient patient = patientRepository.findById(request.getPatientId()).orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + request.getPatientId()));
        Doctor doctor = doctorRepository.findById(request.getDoctorId()).orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + request.getDoctorId()));
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId()).orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + request.getAppointmentId()));

        if (!appointment.getPatient().getId().equals(request.getPatientId())) {
            throw new IllegalArgumentException("Invalid patient: This appointment does not belong to the given patient");
        }

        if (!appointment.getDoctor().getId().equals(request.getDoctorId())) {
            throw new IllegalArgumentException("Invalid doctor: This appointment does not belong to the given doctor");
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
        return mapToResponse(saved);
    }

    /**
     * Fetch a prescription by its ID.
     * @param id prescription ID
     * @return PrescriptionResponseDto
     */
    @Override
    public PrescriptionResponseDto getPrescriptionById(Long id) {
        log.info("Fetching prescriptions with id ={}", id);
        Prescription prescription = prescriptionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id " + id));
        return mapToResponse(prescription);

    }

    /**
     * Fetch all prescriptions in the system.
     * @return list of PrescriptionResponseDto
     */
    @Override

    public List<PrescriptionResponseDto> getAllPrescriptions() {
        log.info("Fetching all prescriptions");
        List<Prescription> prescriptions = prescriptionRepository.findAll();
        return prescriptions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch all prescriptions for a specific patient.
     * @param patientId patient ID
     * @return list of PrescriptionResponseDto
     */
    @Override
    public List<PrescriptionResponseDto> getPrescriptionByPatient(Long patientId) {
        log.info("Fetching prescription for patientId = {}", patientId);

        return prescriptionRepository.findByPatientId(patientId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch all prescriptions created by a specific doctor.
     * @param doctorId doctor ID
     * @return list of PrescriptionResponseDto
     */
    @Override
    public List<PrescriptionResponseDto> getAllPrescriptionByDoctor(Long doctorId) {
        log.info("Fetching prescription for doctorId = {}", doctorId);

        return prescriptionRepository.findByDoctorId(doctorId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Maps Prescription entity to PrescriptionResponseDto.
     * @param prescription Prescription entity
     * @return PrescriptionResponseDto
     */
    private PrescriptionResponseDto mapToResponse(Prescription prescription) {
        return PrescriptionResponseDto.builder().id(prescription.getId()).patientId(prescription.getPatient().getId()).patientName(prescription.getPatient().getName()).doctorId(prescription.getDoctor().getId()).doctorName(prescription.getDoctor().getName()).doctorSpecialization(prescription.getDoctor().getSpecialization()).appointmentId(prescription.getAppointment().getId()).diagnosis(prescription.getDiagnosis()).medicines(prescription.getMedicines()).notes(prescription.getNotes()).prescriptionDate(prescription.getPrescriptionDate()).build();
    }
}

