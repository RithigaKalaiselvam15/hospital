package com.example.hospital.service.impl;

import com.example.hospital.dto.request.AppointmentRequestDto;
import com.example.hospital.dto.response.AppointmentResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.enums.AppointmentStatus;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.AppointmentMapper;
import com.example.hospital.repository.*;
import com.example.hospital.service.AppointmentService;
import com.example.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final BillRepository billRepository;
    private final AppointmentMapper appointmentMapper;
    private final DoctorService doctorService;

    /**
     * Schedule a new appointment.
     */
    @Override
    @Transactional
    public AppointmentResponseDto scheduleAppointment(AppointmentRequestDto request) {
        log.info("Scheduling appointment -> patientId={}, doctorId={}", request.getPatientId(), request.getDoctorId());

        Patient patient = patientRepository.findById(request.getPatientId()).orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + request.getPatientId()));

        Doctor doctor = doctorRepository.findById(request.getDoctorId()).orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + request.getDoctorId()));

        if (!doctorService.isDoctorActive(doctor.getId())) {
            log.error("Doctor id={} is currently inactive", doctor.getId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot schedule appointment: Doctor is currently inactive or not available");
        }

        if (request.getAppointmentDate().isBefore(LocalDate.now()) || (request.getAppointmentDate().isEqual(LocalDate.now()) && request.getAppointmentTime().isBefore(LocalTime.now()))) {
            log.error("Cannot schedule appointment in the past for patientId={}, doctorId={}", request.getPatientId(), request.getDoctorId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment cannot be in the past");
        }

        if (appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTime(doctor.getId(), request.getAppointmentDate(), request.getAppointmentTime())) {
            log.error("Cannot schedule appointment: Doctor id={} already has an appointment on {} at {}", doctor.getId(), request.getAppointmentDate(), request.getAppointmentTime());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Doctor is not available at this time");
        }

        if (appointmentRepository.existsByPatientIdAndAppointmentDateAndAppointmentTime(patient.getId(), request.getAppointmentDate(), request.getAppointmentTime())) {
            log.error("Cannot schedule appointment: Patient id={} already has an appointment on {} at {}", patient.getId(), request.getAppointmentDate(), request.getAppointmentTime());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Patient already has an appointment at this time");
        }


        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setPatientName(patient.getName());
        appointment.setDoctorName(doctor.getName());
        appointment.setDoctorSpecialization(doctor.getSpecialization());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment scheduled successfully with id={}", saved.getId());
        return appointmentMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponseDto findAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
        return appointmentMapper.toDto(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponseDto> listAppointments(Pageable pageable) {
        return appointmentRepository.findAll(pageable).map(appointmentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponseDto> getAppointmentsByPatient(Long patientId, Pageable pageable) {
        return appointmentRepository.findByPatientId(patientId, pageable).map(appointmentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponseDto> getScheduledAppointments(Pageable pageable) {
        return appointmentRepository.findByStatus(AppointmentStatus.SCHEDULED, pageable).map(appointmentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponseDto> getCancelledAppointments(Pageable pageable) {
        return appointmentRepository.findByStatus(AppointmentStatus.CANCELLED, pageable).map(appointmentMapper::toDto);
    }

    @Override
    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            log.error("Cannot cancel appointment id={}: already cancelled", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment is already cancelled");
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            log.error("Cannot cancel appointment id={}: already completed", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completed appointment cannot be cancelled");
        }
        if (prescriptionRepository.existsByAppointmentId(id)) {
            log.error("Cannot cancel appointment id={}: prescription already generated", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot cancel appointment. Prescription already generated.");
        }
        if (billRepository.existsByAppointmentId(id)) {
            log.error("Cannot cancel appointment id={}: bill already generated", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot cancel appointment. Bill already generated.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public void completeAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            log.error("Cannot complete appointment id={}: appointment is cancelled", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cancelled appointment cannot be completed");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            log.error("Cannot complete appointment id={}: already completed", id);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment already completed");
        }
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        if (appointment.getAppointmentDate().isAfter(today) || (appointment.getAppointmentDate().isEqual(today) && appointment.getAppointmentTime().isAfter(now))) {
            log.error("Cannot complete appointment id={}: appointment is scheduled in the future ({} {})", id, appointment.getAppointmentDate(), appointment.getAppointmentTime());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot mark appointment as completed. Appointment is scheduled in the future.");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponseDto> getCompletedAppointments(Pageable pageable) {
        return appointmentRepository.findByStatus(AppointmentStatus.COMPLETED, pageable).map(appointmentMapper::toDto);
    }
}