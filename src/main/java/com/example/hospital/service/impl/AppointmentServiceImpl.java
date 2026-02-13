package com.example.hospital.service.impl;

import com.example.hospital.dto.request.AppointmentRequestDto;
import com.example.hospital.dto.response.AppointmentResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of AppointmentService.
 * <p>
 * Handles scheduling, fetching, listing, and cancelling appointments.
 * Maps Appointment entities to AppointmentResponseDto for API responses.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    /**
     * Schedule a new appointment.
     * Checks if patient and doctor exist and ensures doctor is available.
     * @param request the appointment request DTO
     * @return AppointmentResponseDto with saved appointment details
     */
    @Override
    public AppointmentResponseDto scheduleAppointment(AppointmentRequestDto request) {
        log.info("Scheduling appointment -> patientId={},doctorId={}", request.getPatientId(), request.getDoctorId());
        Patient patient = patientRepository.findById(request.getPatientId()).orElseThrow(() -> {
            log.error("Patient not found : {}", request.getPatientId());
            return new ResourceNotFoundException("Patient not found with id " + request.getPatientId());
        });

        Doctor doctor = doctorRepository.findById(request.getDoctorId()).orElseThrow(() -> {
            log.error("Doctor not found : {}", request.getDoctorId());
            return new ResourceNotFoundException("Doctor not found with id " + request.getDoctorId());
        });
        boolean exists = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTime(request.getDoctorId(), request.getAppointmentDate(), request.getAppointmentTime());

        if (exists) {
            log.error("Doctor already has an appointment at this time");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Doctor is not available at this time");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setStatus("SCHEDULED");
        appointment.setPatientName(patient.getName());
        appointment.setDoctorName(doctor.getName());
        appointment.setDoctorSpecialization(doctor.getSpecialization());

        Appointment saved = appointmentRepository.save(appointment);

        log.info("Appointment successfully scheduled with id={}", saved.getId());
        return mapToResponse(saved);
    }

    /**
     * Fetch an appointment by ID.
     * @param id the appointment ID
     * @return AppointmentResponseDto
     */
    @Override
    public AppointmentResponseDto findAppointment(Long id) {
        log.info("Fetching appointment id = {}", id);
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> {
            log.error("Apppointment not found  id ={}", id);
            return new ResourceNotFoundException("Appointment not found with id " + id);
        });

        return mapToResponse(appointment);


    }

    /**
     * List all appointments.
     * @return list of AppointmentResponseDto
     */

    @Override
    public List<AppointmentResponseDto> listAppointments() {
        log.info("Fetching all appointments");
        return appointmentRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch all appointments for a specific patient.
     * @param patientId the patient ID
     * @return list of AppointmentResponseDto
     */

    @Override
    public List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId) {
        log.info("Fetching appointment history for patientId={}", patientId);
        return appointmentRepository.findByPatientId(patientId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch all scheduled appointments.
     * @return list of AppointmentResponseDto
     */
    @Override
    public List<AppointmentResponseDto> getScheduledAppointments() {
        log.info("Fetching all scheduled appointments");
        return appointmentRepository.findByStatus("SCHEDULED").stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch all cancelled appointments.
     * @return list of AppointmentResponseDto
     */

    @Override
    public List<AppointmentResponseDto> getCancelledAppointments() {
        log.info("Fetching all cancelled appointments");
        return appointmentRepository.findByStatus("CANCELLED").stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Cancel an appointment by updating its status to "CANCELLED".
     * @param id the appointment ID
     */


    @Override
    public void cancelAppointment(Long id) {
        log.info("Cancelling appointment id = {}", id);
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> {
            log.error("Apppointment not found  id ={}", id);
            return new ResourceNotFoundException("Appointment not found with id " + id);
        });

        appointment.setStatus("CANCELLED");
        appointmentRepository.save(appointment);

        log.info("Appointment cancelled successfully id={}", id);
    }


    /**
     * Maps an Appointment entity to AppointmentResponseDto.
     * @param appointment the Appointment entity
     * @return mapped AppointmentResponseDto
     */

    private AppointmentResponseDto mapToResponse(Appointment appointment) {
        return AppointmentResponseDto.builder().id(appointment.getId()).patientId(appointment.getPatient().getId()).patientName(appointment.getPatient().getName()).doctorId(appointment.getDoctor().getId()).doctorName(appointment.getDoctor().getName()).doctorSpecialization(appointment.getDoctor().getSpecialization()).appointmentDate(appointment.getAppointmentDate()).appointmentTime(appointment.getAppointmentTime()).status(appointment.getStatus()).build();
    }


}


