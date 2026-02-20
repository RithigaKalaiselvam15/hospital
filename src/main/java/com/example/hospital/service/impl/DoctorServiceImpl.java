package com.example.hospital.service.impl;

import com.example.hospital.dto.request.DoctorRequestDto;
import com.example.hospital.dto.response.DoctorResponseDto;
import com.example.hospital.entity.Doctor;
import com.example.hospital.enums.DoctorStatus;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.mapper.DoctorMapper;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Slf4j
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorMapper doctorMapper;

    /**
     * Register a new doctor. Status defaults to ACTIVE and activeFrom defaults to today.
     */
    @Override
    @Transactional
    public DoctorResponseDto registerDoctor(DoctorRequestDto requestDTO) {
        log.info("Registering doctor: {}", requestDTO.getName());

        if (doctorRepository.existsByEmail(requestDTO.getEmail())) {
            log.error("Doctor email already exists: {}", requestDTO.getEmail());
            throw new IllegalArgumentException("Doctor email already exists: " + requestDTO.getEmail());
        }

        Doctor doctor = doctorMapper.toEntity(requestDTO);


        if (doctor.getStatus() == null) {
            doctor.setStatus(DoctorStatus.ACTIVE);
        }
        if (doctor.getActiveFrom() == null) {
            doctor.setActiveFrom(LocalDate.now());
        }
        doctor.setActiveUntil(null);

        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Doctor registered successfully with id: {}", savedDoctor.getId());
        return doctorMapper.toDto(savedDoctor);
    }

    /**
     * Fetch all doctors with pagination.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<DoctorResponseDto> getAllDoctors(int page, int size) {
        log.info("Fetching doctors - page: {}, size: {}", page, size);
        return doctorRepository.findAll(PageRequest.of(page, size)).map(doctorMapper::toDto);
    }

    /**
     * Fetch a doctor by ID.
     */
    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDto getDoctorById(Long id) {
        log.info("Fetching doctor with id: {}", id);
        Doctor doctor = getDoctorOrThrow(id);
        return doctorMapper.toDto(doctor);
    }

    /**
     * Update doctor details (partial updates supported).
     */
    @Override
    @Transactional
    public DoctorResponseDto updateDoctor(Long id, DoctorRequestDto requestDTO) {
        log.info("Updating doctor with id: {}", id);

        Doctor doctor = getDoctorOrThrow(id);


        if (requestDTO.getEmail() != null && !requestDTO.getEmail().equals(doctor.getEmail())) {
            boolean exists = doctorRepository.existsByEmailAndIdNot(requestDTO.getEmail(), id);
            if (exists) {
                log.error("Email conflict for doctor id {}: {}", id, requestDTO.getEmail());
                throw new IllegalArgumentException("Doctor email already exists: " + requestDTO.getEmail());
            }
        }


        doctorMapper.updateDoctorFromDto(requestDTO, doctor);

        Doctor updatedDoctor = doctorRepository.save(doctor);
        log.info("Doctor updated successfully with id: {}", id);
        return doctorMapper.toDto(updatedDoctor);
    }

    /**
     * Update doctor's status (ACTIVE / INACTIVE) and adjust activeFrom / activeUntil accordingly.
     */
    @Override
    @Transactional
    public DoctorResponseDto updateDoctorStatus(Long id, DoctorStatus status) {
        log.info("Updating status for doctor id: {} to {}", id, status);

        Doctor doctor = getDoctorOrThrow(id);

        doctor.setStatus(status);

        if (status == DoctorStatus.INACTIVE) {
            doctor.setActiveUntil(LocalDate.now());
        } else { // ACTIVE
            doctor.setActiveUntil(null);
            if (doctor.getActiveFrom() == null) {
                doctor.setActiveFrom(LocalDate.now());
            }
        }

        Doctor updatedDoctor = doctorRepository.save(doctor);
        log.info("Doctor status updated successfully for id: {}", id);
        return doctorMapper.toDto(updatedDoctor);
    }

    /**
     * Helper method to fetch doctor or throw exception.
     */
    private Doctor getDoctorOrThrow(Long id) {
        return doctorRepository.findById(id).orElseThrow(() -> {
            log.error("Doctor not found with id: {}", id);
            return new ResourceNotFoundException("Doctor not found with id: " + id);
        });
    }

    /**
     * Utility method to check if doctor is currently active (can be used in appointment booking).
     */
    public boolean isDoctorActive(Long doctorId) {
        Doctor doctor = getDoctorOrThrow(doctorId);
        boolean active = doctor.getStatus() == DoctorStatus.ACTIVE && (doctor.getActiveUntil() == null || !LocalDate.now().isAfter(doctor.getActiveUntil()));
        if (!active) {
            log.warn("Doctor id={} is not active today (status={}, activeUntil={})", doctorId, doctor.getStatus(), doctor.getActiveUntil());
        }
        return active;
    }
}



