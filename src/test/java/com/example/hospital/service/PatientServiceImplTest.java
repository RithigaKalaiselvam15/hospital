package com.example.hospital.service;

import com.example.hospital.dto.request.PatientRequestDto;
import com.example.hospital.dto.response.PatientResponseDto;
import com.example.hospital.entity.Patient;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.PatientMapper;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.impl.PatientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientMapper patientMapper;

    @InjectMocks
    private PatientServiceImpl patientService;

    @Test
    void register_shouldSavePatientSuccessfully() {

        PatientRequestDto request = new PatientRequestDto();
        request.setName("John");
        request.setEmail("john@test.com");

        Patient patient = new Patient();
        patient.setId(1L);

        PatientResponseDto responseDto = PatientResponseDto.builder()
                .id(1L)
                .build();


        when(patientRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(patientMapper.toEntity(request)).thenReturn(patient);
        when(patientRepository.save(patient)).thenReturn(patient);
        when(patientMapper.toDto(patient)).thenReturn(responseDto);

        PatientResponseDto result = patientService.register(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(patientRepository).save(patient);
    }

    @Test
    void register_shouldThrowExceptionWhenEmailExists() {

        PatientRequestDto request = new PatientRequestDto();
        request.setEmail("john@test.com");

        when(patientRepository.existsByEmail("john@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> patientService.register(request));

        verify(patientRepository, never()).save(any());
    }

    @Test
    void findById_shouldReturnPatient() {

        Patient patient = new Patient();
        patient.setId(1L);

        PatientResponseDto responseDto = PatientResponseDto.builder()
                .id(1L)
                .build();


        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(patientMapper.toDto(patient)).thenReturn(responseDto);

        PatientResponseDto result = patientService.findById(1L);

        assertEquals(1L, result.getId());
    }


    @Test
    void findById_shouldThrowExceptionWhenNotFound() {

        when(patientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> patientService.findById(1L));
    }


    @Test
    void modify_shouldUpdatePatientSuccessfully() {

        Long id = 1L;

        PatientRequestDto request = new PatientRequestDto();
        request.setEmail("new@test.com");

        Patient patient = new Patient();
        patient.setId(id);

        PatientResponseDto responseDto = PatientResponseDto.builder()
                .id(id)
                .build();


        when(patientRepository.findById(id)).thenReturn(Optional.of(patient));
        when(patientRepository.existsByEmailAndIdNot("new@test.com", id)).thenReturn(false);
        when(patientRepository.save(patient)).thenReturn(patient);
        when(patientMapper.toDto(patient)).thenReturn(responseDto);

        PatientResponseDto result = patientService.modify(id, request);

        assertEquals(id, result.getId());
        verify(patientRepository).save(patient);
    }


    @Test
    void findAll_shouldReturnPagedPatients() {

        Patient patient = new Patient();
        patient.setId(1L);

        PatientResponseDto responseDto = PatientResponseDto.builder()
                .id(1L)
                .build();


        Page<Patient> page = new PageImpl<>(java.util.List.of(patient));

        when(patientRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(patientMapper.toDto(patient)).thenReturn(responseDto);

        Page<PatientResponseDto> result = patientService.findAll(0, 5);

        assertEquals(1, result.getTotalElements());
    }
}