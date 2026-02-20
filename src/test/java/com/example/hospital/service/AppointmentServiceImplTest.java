package com.example.hospital.service;

import com.example.hospital.dto.request.AppointmentRequestDto;
import com.example.hospital.dto.response.AppointmentResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.enums.AppointmentStatus;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.AppointmentMapper;
import com.example.hospital.repository.*;
import com.example.hospital.service.impl.AppointmentServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private PrescriptionRepository prescriptionRepository;
    @Mock
    private BillRepository billRepository;
    @Mock
    private AppointmentMapper appointmentMapper;
    @Mock
    private DoctorService doctorService;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private Patient patient;
    private Doctor doctor;
    private Appointment appointment;
    private AppointmentRequestDto requestDto;
    private AppointmentResponseDto responseDto;

    @BeforeEach
    void setup() {

        patient = new Patient();
        patient.setId(1L);
        patient.setName("Rithiga");

        doctor = new Doctor();
        doctor.setId(2L);
        doctor.setName("Dr John");
        doctor.setSpecialization("Cardiology");

        appointment = new Appointment();
        appointment.setId(10L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(LocalDate.now().plusDays(1));
        appointment.setAppointmentTime(LocalTime.of(10, 0));
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        requestDto = new AppointmentRequestDto();
        requestDto.setPatientId(1L);
        requestDto.setDoctorId(2L);
        requestDto.setAppointmentDate(LocalDate.now().plusDays(1));
        requestDto.setAppointmentTime(LocalTime.of(10, 0));

        responseDto = AppointmentResponseDto.builder().id(10L).patientName("Rithiga").doctorName("Dr John").status(String.valueOf(AppointmentStatus.SCHEDULED)).build();
    }


    @Test
    void testScheduleAppointment_Success() {

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(doctorService.isDoctorActive(2L)).thenReturn(true);
        when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTime(any(), any(), any())).thenReturn(false);
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndAppointmentTime(any(), any(), any())).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);
        when(appointmentMapper.toDto(appointment)).thenReturn(responseDto);

        AppointmentResponseDto result = appointmentService.scheduleAppointment(requestDto);

        assertNotNull(result);
        assertEquals("Dr John", result.getDoctorName());
        verify(appointmentRepository).save(any(Appointment.class));
    }


    @Test
    void testScheduleAppointment_DoctorInactive() {

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(doctorService.isDoctorActive(2L)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> appointmentService.scheduleAppointment(requestDto));
    }


    @Test
    void testScheduleAppointment_PatientNotFound() {

        when(patientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> appointmentService.scheduleAppointment(requestDto));
    }


    @Test
    void testFindAppointment_Success() {

        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(appointmentMapper.toDto(appointment)).thenReturn(responseDto);

        AppointmentResponseDto result = appointmentService.findAppointment(10L);

        assertEquals(10L, result.getId());
    }

    @Test
    void testFindAppointment_NotFound() {

        when(appointmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> appointmentService.findAppointment(10L));
    }


    @Test
    void testCancelAppointment_Success() {

        appointment.setStatus(AppointmentStatus.SCHEDULED);

        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(prescriptionRepository.existsByAppointmentId(10L)).thenReturn(false);
        when(billRepository.existsByAppointmentId(10L)).thenReturn(false);

        appointmentService.cancelAppointment(10L);

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
        verify(appointmentRepository).save(appointment);
    }


    @Test
    void testCancelAppointment_AlreadyCancelled() {

        appointment.setStatus(AppointmentStatus.CANCELLED);
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

        assertThrows(ResponseStatusException.class, () -> appointmentService.cancelAppointment(10L));
    }


    @Test
    void testCompleteAppointment_Success() {

        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setAppointmentDate(LocalDate.now().minusDays(1));

        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

        appointmentService.completeAppointment(10L);

        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void testCompleteAppointment_FutureDate() {

        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setAppointmentDate(LocalDate.now().plusDays(2));

        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

        assertThrows(ResponseStatusException.class, () -> appointmentService.completeAppointment(10L));
    }

    @Test
    void testListAppointments() {

        Pageable pageable = PageRequest.of(0, 5);
        Page<Appointment> page = new PageImpl<>(java.util.List.of(appointment));

        when(appointmentRepository.findAll(pageable)).thenReturn(page);
        when(appointmentMapper.toDto(appointment)).thenReturn(responseDto);

        Page<AppointmentResponseDto> result = appointmentService.listAppointments(pageable);

        assertEquals(1, result.getTotalElements());
    }
}