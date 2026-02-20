package com.example.hospital.controller;

import com.example.hospital.dto.request.AppointmentRequestDto;
import com.example.hospital.dto.response.AppointmentResponseDto;
import com.example.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * Controller for managing hospital appointments.
 * <p>
 * Provides endpoints to book, retrieve, list, cancel, and filter appointments
 * by patient or status.
 * </p>
 */

@RestController
@RequestMapping("/Appointment-api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * Book a new appointment.
     *
     * @param request AppointmentRequestDto containing patient, doctor, date, and time details
     * @return AppointmentResponseDto of the created appointment with HTTP status 201 (Created)
     */

    @PostMapping("/appointment/book")
    public ResponseEntity<AppointmentResponseDto> bookAppointment(@Valid @RequestBody AppointmentRequestDto request) {
        return new ResponseEntity<>(appointmentService.scheduleAppointment(request), HttpStatus.CREATED);
    }

    /**
     * Get a specific appointment by its ID.
     *
     * @param id the appointment ID
     * @return AppointmentResponseDto for the requested appointment with HTTP status 200 (OK)
     */


    @GetMapping("/appointment/{id}")
    public ResponseEntity<AppointmentResponseDto> getAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.findAppointment(id));
    }

    /**
     * Retrieve all appointments in the system.
     *
     * @return List of AppointmentResponseDto for all appointments with HTTP status 200 (OK)
     */


    @GetMapping("/appointments/all")
    public ResponseEntity<Page<AppointmentResponseDto>> getAllAppointments(@ParameterObject Pageable pageable) {
        return ResponseEntity.ok(appointmentService.listAppointments(pageable));
    }


    /**
     * Retrieve all appointments for a specific patient.
     *
     * @param patientId the patient ID
     * @return List of AppointmentResponseDto for the patient with HTTP status 200 (OK)
     */

    @GetMapping("/appointment/patient/{patientId}")
    public ResponseEntity<Page<AppointmentResponseDto>> getPatientAppointments(@PathVariable Long patientId, @ParameterObject Pageable pageable) {

        return ResponseEntity.ok(appointmentService.getAppointmentsByPatient(patientId, pageable));
    }


    /**
     * Retrieve all scheduled appointments.
     *
     * @return List of AppointmentResponseDto with status 'scheduled' with HTTP status 200 (OK)
     */

    @GetMapping("/appointments/status/scheduled")
    public ResponseEntity<Page<AppointmentResponseDto>> getScheduledAppointments(@ParameterObject Pageable pageable) {

        return ResponseEntity.ok(appointmentService.getScheduledAppointments(pageable));
    }

    /**
     * Retrieve all cancelled appointments.
     *
     * @return List of AppointmentResponseDto with status 'cancelled' with HTTP status 200 (OK)
     */

    @GetMapping("/appointments/status/cancelled")
    public ResponseEntity<Page<AppointmentResponseDto>> getCancelledAppointments(@ParameterObject Pageable pageable) {

        return ResponseEntity.ok(appointmentService.getCancelledAppointments(pageable));
    }


    /**
     * Cancel an appointment by its ID.
     *
     * @param id the appointment ID
     * @return Success message with HTTP status 200 (OK)
     */

    @PatchMapping("/appointment/cancel/{id}")
    public ResponseEntity<String> cancelAppointment(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.ok("Appointment cancelled successfully");
    }

    @PatchMapping("/appointment/complete/{id}")
    public ResponseEntity<String> completeAppointment(@PathVariable Long id) {
        appointmentService.completeAppointment(id);
        return ResponseEntity.ok("Appointment marked as completed");
    }

    @GetMapping("/appointments/status/completed")
    public ResponseEntity<Page<AppointmentResponseDto>> getCompletedAppointments(@ParameterObject Pageable pageable) {
        return ResponseEntity.ok(appointmentService.getCompletedAppointments(pageable));
    }


}

