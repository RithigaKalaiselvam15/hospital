package com.example.hospital.mapper;


import com.example.hospital.dto.response.BillResponseDto;
import com.example.hospital.entity.Bill;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BillMapper {

    @Mapping(source = "patient.id", target = "patientId")
    @Mapping(source = "patient.name", target = "patientName")
    @Mapping(source = "appointment.id", target = "appointmentId")
    BillResponseDto toDto(Bill bill);
}
