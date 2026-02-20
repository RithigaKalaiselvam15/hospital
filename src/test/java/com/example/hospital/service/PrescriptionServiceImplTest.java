package com.example.hospital.service;

import com.example.hospital.dto.request.PrescriptionRequestDto;
import com.example.hospital.dto.response.PrescriptionResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.Prescription;
import com.example.hospital.enums.AppointmentStatus;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.PrescriptionMapper;
import com.example.hospital.repository.*;
import com.example.hospital.service.impl.PrescriptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceImplTest {

    @Mock private PrescriptionRepository prescriptionRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private PrescriptionMapper prescriptionMapper;

    @InjectMocks
    private PrescriptionServiceImpl prescriptionService;

    private Patient patient;
    private Doctor doctor;
    private Appointment appointment;
    private Prescription prescription;
    private PrescriptionRequestDto requestDto;
    private PrescriptionResponseDto responseDto;

    @BeforeEach
    void setup() {

        patient = new Patient();
        patient.setId(1L);
        patient.setName("Rithiga");

        doctor = new Doctor();
        doctor.setId(2L);
        doctor.setName("Dr John");

        appointment = new Appointment();
        appointment.setId(10L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStatus(AppointmentStatus.COMPLETED);

        prescription = new Prescription();
        prescription.setId(100L);
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setAppointment(appointment);
        prescription.setDiagnosis("Fever");
        prescription.setMedicines("Paracetamol");
        prescription.setPrescriptionDate(LocalDate.now());

        requestDto = PrescriptionRequestDto.builder()
                .patientId(1L)
                .doctorId(2L)
                .appointmentId(10L)
                .diagnosis("Fever")
                .medicines("Paracetamol")
                .notes("Take rest")
                .build();


        responseDto = PrescriptionResponseDto.builder()
                .id(100L)
                .patientName("Rithiga")
                .doctorName("Dr John")
                .diagnosis("Fever")
                .medicines("Paracetamol")
                .build();
    }


    @Test
    void testCreatePrescription_Success() {

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(prescriptionRepository.existsByAppointmentId(10L)).thenReturn(false);
        when(prescriptionRepository.save(any(Prescription.class))).thenReturn(prescription);
        when(prescriptionMapper.toDto(prescription)).thenReturn(responseDto);

        PrescriptionResponseDto result = prescriptionService.createPrescription(requestDto);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("Fever", result.getDiagnosis());
        verify(prescriptionRepository).save(any(Prescription.class));
    }

    @Test
    void testCreatePrescription_AppointmentNotCompleted() {
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

        assertThrows(ResponseStatusException.class,
                () -> prescriptionService.createPrescription(requestDto));
    }


    @Test
    void testCreatePrescription_AlreadyExists() {

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(prescriptionRepository.existsByAppointmentId(10L)).thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> prescriptionService.createPrescription(requestDto));
    }


    @Test
    void testCreatePrescription_PatientNotFound() {
        when(patientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> prescriptionService.createPrescription(requestDto));
    }


    @Test
    void testCreatePrescription_DoctorNotFound() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> prescriptionService.createPrescription(requestDto));
    }


    @Test
    void testCreatePrescription_AppointmentNotFound() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> prescriptionService.createPrescription(requestDto));
    }


    @Test
    void testGetPrescriptionById_Success() {
        when(prescriptionRepository.findById(100L)).thenReturn(Optional.of(prescription));
        when(prescriptionMapper.toDto(prescription)).thenReturn(responseDto);

        PrescriptionResponseDto result = prescriptionService.getPrescriptionById(100L);

        assertNotNull(result);
        assertEquals(100L, result.getId());
    }


    @Test
    void testGetPrescriptionById_NotFound() {
        when(prescriptionRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> prescriptionService.getPrescriptionById(100L));
    }


    @Test
    void testGetAllPrescriptions() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Prescription> page = new PageImpl<>(java.util.List.of(prescription));

        when(prescriptionRepository.findAll(pageable)).thenReturn(page);
        when(prescriptionMapper.toDto(prescription)).thenReturn(responseDto);

        Page<PrescriptionResponseDto> result = prescriptionService.getAllPrescriptions(0, 5);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testGetPrescriptionByPatient() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Prescription> page = new PageImpl<>(java.util.List.of(prescription));

        when(prescriptionRepository.findByPatientId(1L, pageable)).thenReturn(page);
        when(prescriptionMapper.toDto(prescription)).thenReturn(responseDto);

        Page<PrescriptionResponseDto> result = prescriptionService.getPrescriptionByPatient(1L, 0, 5);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testGetAllPrescriptionByDoctor() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Prescription> page = new PageImpl<>(java.util.List.of(prescription));

        when(prescriptionRepository.findByDoctorId(2L, pageable)).thenReturn(page);
        when(prescriptionMapper.toDto(prescription)).thenReturn(responseDto);

        Page<PrescriptionResponseDto> result = prescriptionService.getAllPrescriptionByDoctor(2L, 0, 5);

        assertEquals(1, result.getTotalElements());
    }
}