package com.example.hospital.mapper;

import com.example.hospital.dto.response.PrescriptionResponseDto;
import com.example.hospital.entity.Prescription;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PrescriptionMapper {

    @Mapping(source = "patient.id", target = "patientId")
    @Mapping(source = "patient.name", target = "patientName")
    @Mapping(source = "doctor.id", target = "doctorId")
    @Mapping(source = "doctor.name", target = "doctorName")
    @Mapping(source = "doctor.specialization", target = "doctorSpecialization")
    @Mapping(source = "appointment.id", target = "appointmentId")
    PrescriptionResponseDto toDto(Prescription prescription);
}
