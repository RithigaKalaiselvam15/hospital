package com.example.hospital.service;

import com.example.hospital.dto.request.DoctorRequestDto;
import com.example.hospital.dto.response.DoctorResponseDto;
import com.example.hospital.entity.Doctor;
import com.example.hospital.enums.DoctorStatus;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.DoctorMapper;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.service.impl.DoctorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;


import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DoctorServiceImplTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private DoctorMapper doctorMapper;

    @InjectMocks
    private DoctorServiceImpl doctorService;

    private Doctor doctor;
    private DoctorRequestDto requestDto;
    private DoctorResponseDto responseDto;

    @BeforeEach
    void setup() {
        doctor = new Doctor();
        doctor.setId(1L);
        doctor.setName("Dr John");
        doctor.setEmail("john@test.com");
        doctor.setStatus(DoctorStatus.ACTIVE);
        doctor.setActiveFrom(LocalDate.now());

        requestDto = new DoctorRequestDto();
        requestDto.setName("Dr John");
        requestDto.setEmail("john@test.com");

        responseDto = DoctorResponseDto.builder()
                .id(1L)
                .name("Dr John")
                .email("john@test.com")
                .status(DoctorStatus.ACTIVE)
                .build();


    }


    @Test
    void testRegisterDoctor_Success() {

        when(doctorRepository.existsByEmail(requestDto.getEmail())).thenReturn(false);
        when(doctorMapper.toEntity(requestDto)).thenReturn(doctor);
        when(doctorRepository.save(any(Doctor.class))).thenReturn(doctor);
        when(doctorMapper.toDto(doctor)).thenReturn(responseDto);

        DoctorResponseDto result = doctorService.registerDoctor(requestDto);

        assertNotNull(result);
        assertEquals("Dr John", result.getName());
        verify(doctorRepository).save(any(Doctor.class));
    }


    @Test
    void testRegisterDoctor_EmailExists() {
        when(doctorRepository.existsByEmail(requestDto.getEmail())).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> doctorService.registerDoctor(requestDto));
    }


    @Test
    void testGetDoctorById_Success() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(doctorMapper.toDto(doctor)).thenReturn(responseDto);

        DoctorResponseDto result = doctorService.getDoctorById(1L);

        assertEquals(1L, result.getId());
    }


    @Test
    void testGetDoctorById_NotFound() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> doctorService.getDoctorById(1L));
    }


    @Test
    void testUpdateDoctorStatus_Inactive() {

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(doctorRepository.save(any(Doctor.class))).thenReturn(doctor);
        when(doctorMapper.toDto(any(Doctor.class))).thenReturn(responseDto);

        DoctorResponseDto result =
                doctorService.updateDoctorStatus(1L, DoctorStatus.INACTIVE);

        assertNotNull(result);
        verify(doctorRepository).save(any(Doctor.class));
    }


    @Test
    void testIsDoctorActive_True() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        boolean result = doctorService.isDoctorActive(1L);

        assertTrue(result);
    }


    @Test
    void testIsDoctorActive_False() {
        doctor.setStatus(DoctorStatus.INACTIVE);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        boolean result = doctorService.isDoctorActive(1L);

        assertFalse(result);
    }
}