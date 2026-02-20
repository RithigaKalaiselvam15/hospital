package com.example.hospital.mapper;


import com.example.hospital.dto.request.PatientRequestDto;
import com.example.hospital.dto.response.PatientResponseDto;
import com.example.hospital.entity.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    PatientResponseDto toDto(Patient patient);

    Patient toEntity(PatientRequestDto dto);

    void updatePatientFromDto(PatientRequestDto dto, @MappingTarget Patient patient);
}
