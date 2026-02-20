package com.example.hospital.service;

import com.example.hospital.dto.request.DoctorRequestDto;
import com.example.hospital.dto.response.DoctorResponseDto;
import com.example.hospital.enums.DoctorStatus;
import org.springframework.data.domain.Page;

/**
 * Service interface for managing Doctors.
 * Provides methods to register, fetch, and update doctor details.
 */
public interface DoctorService {
    /**
     * Register a new doctor in the system.
     *
     * @param dto DoctorRequestDto containing name, specialization, email, and phone
     * @return DoctorResponseDto representing the registered doctor
     */
    DoctorResponseDto registerDoctor(DoctorRequestDto dto);

    /**
     * Fetch all doctors in the system.
     *
     * @return List of DoctorResponseDto for all doctors
     */

    Page<DoctorResponseDto> getAllDoctors(int page, int size);

    /**
     * Fetch a doctor by their ID.
     *
     * @param id ID of the doctor
     * @return DoctorResponseDto of the requested doctor
     */
    DoctorResponseDto getDoctorById(Long id);

    /**
     * Update the details of an existing doctor.
     *
     * @param id  ID of the doctor to update
     * @param dto DoctorRequestDto containing updated doctor information
     * @return DoctorResponseDto of the updated doctor
     */
    DoctorResponseDto updateDoctor(Long id, DoctorRequestDto dto);

    DoctorResponseDto updateDoctorStatus(Long id, DoctorStatus status);

    boolean isDoctorActive(Long doctorId);


}
