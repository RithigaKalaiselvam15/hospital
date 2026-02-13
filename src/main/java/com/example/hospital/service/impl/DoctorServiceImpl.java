package com.example.hospital.service.impl;

import com.example.hospital.dto.request.DoctorRequestDto;
import com.example.hospital.dto.response.DoctorResponseDto;
import com.example.hospital.entity.Doctor;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.stream.Collectors;

/**
 * Implementation of DoctorService.
 * <p>
 * Handles registration, fetching, listing, and updating of doctors.
 * Maps Doctor entities to DoctorResponseDto for API responses.
 * </p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepository doctorRepository;

    /**
     * Registers a new doctor.
     * @param requestDTO DoctorRequestDto containing doctor details
     * @return DoctorResponseDto containing saved doctor details
     */
    @Override
    public DoctorResponseDto registerDoctor(DoctorRequestDto requestDTO) {
        log.info("Registering  doctor:{}", requestDTO.getName());
        Doctor doctor = mapToEntity(requestDTO);
        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Doctor registered Successfully with id:{}", savedDoctor.getId());
        return mapToResponse(savedDoctor);
    }

    /**
     * Retrieves all doctors.
     * @return list of DoctorResponseDto
     */

    @Override
    public List<DoctorResponseDto> getAllDoctors() {
        log.info("Fetching all doctors");
        return doctorRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Fetch a doctor by ID.
     * @param id the doctor ID
     * @return DoctorResponseDto
     */
    @Override
    public DoctorResponseDto getDoctorById(Long id) {
        log.info("Fetching doctor with id : {} ", id);
        Doctor doctor = getDoctorOrThrow(id);
        return mapToResponse(doctor);
    }

    /**
     * Updates a doctor's information.
     * @param id the doctor ID
     * @param requestDTO DoctorRequestDto containing updated details
     * @return DoctorResponseDto with updated details
     */

    @Override
    public DoctorResponseDto updateDoctor(Long id, DoctorRequestDto requestDTO) {
        log.info("Updating doctor with id :{} ", id);
        Doctor doctor = getDoctorOrThrow(id);
        doctor.setName(requestDTO.getName());
        doctor.setSpecialization(requestDTO.getSpecialization());
        doctor.setEmail(requestDTO.getEmail());
        doctor.setPhone(requestDTO.getPhone());
        Doctor updatedDoctor = doctorRepository.save(doctor);
        log.info("Doctor updated successfully  with id : {}", id);
        return mapToResponse(updatedDoctor);
    }

    /**
     * Fetch a doctor by ID or throw ResourceNotFoundException.
     * @param id doctor ID
     * @return Doctor entity
     */

    private Doctor getDoctorOrThrow(Long id) {
        return doctorRepository.findById(id).orElseThrow(() -> {
            log.error("Doctor not found with id : {} ", id);
            return new ResourceNotFoundException("Doctor not found with id :" + id);
        });
    }

    /**
     * Maps DoctorRequestDto to Doctor entity.
     * @param dto DoctorRequestDto
     * @return Doctor entity
     */
    private Doctor mapToEntity(DoctorRequestDto dto) {
        Doctor doctor = new Doctor();
        doctor.setName(dto.getName());
        doctor.setSpecialization(dto.getSpecialization());
        doctor.setEmail(dto.getEmail());
        doctor.setPhone(dto.getPhone());
        return doctor;
    }

    /**
     * Maps Doctor entity to DoctorResponseDto.
     * @param doctor Doctor entity
     * @return DoctorResponseDto
     */

    private DoctorResponseDto mapToResponse(Doctor doctor) {
        return DoctorResponseDto.builder().id(doctor.getId()).name(doctor.getName()).specialization(doctor.getSpecialization()).email(doctor.getEmail()).phone(doctor.getPhone()).build();

    }


}




