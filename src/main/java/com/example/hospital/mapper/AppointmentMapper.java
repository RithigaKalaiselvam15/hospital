package com.example.hospital.mapper;

import com.example.hospital.dto.response.AppointmentResponseDto;
import com.example.hospital.entity.Appointment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {

    @Mapping(source = "patient.id", target = "patientId")
    @Mapping(source = "patient.name", target = "patientName")
    @Mapping(source = "doctor.id", target = "doctorId")
    @Mapping(source = "doctor.name", target = "doctorName")
    @Mapping(source = "doctor.specialization", target = "doctorSpecialization")
    @Mapping(source = "status", target = "status")
    AppointmentResponseDto toDto(Appointment appointment);
}
