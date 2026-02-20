package com.example.hospital.mapper;

import com.example.hospital.dto.request.DoctorRequestDto;
import com.example.hospital.dto.response.DoctorResponseDto;
import com.example.hospital.entity.Doctor;
import com.example.hospital.enums.DoctorStatus;
import org.mapstruct.*;

/**
 * Mapper for Doctor entity.
 * Handles mapping between DoctorRequestDto, DoctorResponseDto, and Doctor entity.
 */
@Mapper(componentModel = "spring")
public interface DoctorMapper {

    /**
     * Maps Doctor entity to response DTO.
     *
     * @param doctor Doctor entity
     * @return DoctorResponseDto
     */
    DoctorResponseDto toDto(Doctor doctor);

    /**
     * Maps request DTO to Doctor entity.
     * Ignores id to allow creation of new Doctor.
     * ActiveFrom and ActiveUntil are handled internally in entity (@PrePersist).
     *
     * @param dto DoctorRequestDto
     * @return Doctor entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "activeFrom", ignore = true)
    @Mapping(target = "activeUntil", ignore = true)
    Doctor toEntity(DoctorRequestDto dto);

    /**
     * Updates existing Doctor entity from request DTO.
     * Ignores null values so that only provided fields are updated.
     *
     * @param dto    DoctorRequestDto
     * @param doctor existing Doctor entity
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateDoctorFromDto(DoctorRequestDto dto,
                             @MappingTarget Doctor doctor);

    /**
     * Sets default status to ACTIVE for new Doctor if not provided.
     *
     * @param doctor Doctor entity
     */
    @AfterMapping
    default void setDefaultStatus(@MappingTarget Doctor doctor) {
        if (doctor.getStatus() == null) {
            doctor.setStatus(DoctorStatus.ACTIVE);
        }
    }
}