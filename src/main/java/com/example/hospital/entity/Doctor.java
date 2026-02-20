package com.example.hospital.entity;

import com.example.hospital.enums.DoctorStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String specialization;
    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    private DoctorStatus status;

    private LocalDate activeFrom;
    private LocalDate activeUntil;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = DoctorStatus.ACTIVE;
        }
        if (activeFrom == null) {
            activeFrom = LocalDate.now();
        }

    }

    /**
     * Convenience method to check if doctor is currently active
     */
    public boolean isActive() {
        return status == DoctorStatus.ACTIVE &&
                (activeUntil == null || !LocalDate.now().isAfter(activeUntil));
    }
}