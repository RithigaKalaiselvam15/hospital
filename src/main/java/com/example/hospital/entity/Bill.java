package com.example.hospital.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Entity representing a Bill in the hospital system.
 * <p>
 * Stores billing information for a patient including consultation fee, medicine fee,
 * total amount, bill date, associated patient, and appointment.
 * </p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bill {
    /**
     * Primary key for the Bill entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
    /**
     * Fee charged for the consultation.
     */

    private Double consultationFee;
    /**
     * Fee charged for the medicines prescribed.
     */
    private Double medicineFee;
    /**
     * Total amount (consultationFee + medicineFee).
     */
    private Double totalAmount;
    /**
     * Date when the bill was generated.
     */
    private LocalDate billDate;
    /**
     * Patient for whom the bill is generated.
     */

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;
    /**
     * Appointment associated with this bill.
     */
    @OneToOne
    @JoinColumn(name = "appointment_id", unique = true)
    private Appointment appointment;
}
