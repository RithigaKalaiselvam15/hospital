package com.example.hospital.dto.response;

import com.example.hospital.enums.DoctorStatus;
import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object representing the response for a doctor.
 * <p>
 * Contains details of the doctor including ID, name, specialization, email, and phone number.
 * </p>
 */
@Data
@Builder
public class DoctorResponseDto {
    /**
     * Unique identifier for the doctor.
     */
    private Long id;
    /**
     * Full name of the doctor.
     */
    private String name;
    /**
     * Doctor's field of specialization.
     */
    private String specialization;
    /**
     * Email address of the doctor.
     */
    private String email;
    /**
     * Contact phone number of the doctor.
     */
    private String phone;
    private DoctorStatus status;

}
