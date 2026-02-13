package com.example.hospital.service;

import com.example.hospital.dto.request.AppointmentRequestDto;
import com.example.hospital.dto.response.AppointmentResponseDto;

import java.util.List;

/**
 * Service interface for managing Appointments.
 * Provides methods to schedule, fetch, list, and cancel appointments.
 */
public interface AppointmentService {
    /**
     * Schedules a new appointment for a patient with a doctor at a specific date and time.
     *
     * @param request AppointmentRequestDto containing patientId, doctorId, date, and time
     * @return AppointmentResponseDto representing the created appointment
     */
    AppointmentResponseDto scheduleAppointment(AppointmentRequestDto request);

    /**
     * Fetch an appointment by its ID.
     *
     * @param id appointment ID
     * @return AppointmentResponseDto of the requested appointment
     */
    AppointmentResponseDto findAppointment(Long id);

    /**
     * Fetch all appointments in the system.
     *
     * @return List of AppointmentResponseDto
     */
    List<AppointmentResponseDto> listAppointments();

    /**
     * Fetch all appointments with status "SCHEDULED".
     *
     * @return List of scheduled AppointmentResponseDto
     */
    List<AppointmentResponseDto> getScheduledAppointments();

    /**
     * Fetch all appointments with status "CANCELLED".
     *
     * @return List of cancelled AppointmentResponseDto
     */
    List<AppointmentResponseDto> getCancelledAppointments();

    /**
     * Fetch all appointments for a specific patient.
     *
     * @param patientId ID of the patient
     * @return List of AppointmentResponseDto for the patient
     */

    List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId);

    /**
     * Cancel an appointment by its ID.
     *
     * @param id appointment ID to cancel
     */
    void cancelAppointment(Long id);

}
