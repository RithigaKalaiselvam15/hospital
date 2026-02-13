package com.example.hospital.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * Data Transfer Object representing the response for a bill.
 * <p>
 * Contains details of the bill including patient information, appointment, fees, total amount, and bill date.
 * </p>
 */
@Data
@Builder
public class BillResponseDto {
    /**
     * Unique identifier for the bill.
     */
    private Long id;
    /**
     * ID of the patient for whom the bill is generated.
     */
    private Long patientId;
    /**
     * Name of the patient.
     */
    private String patientName;
    /**
     * ID of the appointment associated with the bill.
     */
    private Long appointmentId;
    /**
     * Consultation fee charged to the patient.
     */
    private Double consultationFee;
    /**
     * Medicine fee charged to the patient.
     */
    private Double medicineFee;
    /**
     * Total amount of the bill (consultation fee + medicine fee).
     */
    private Double totalAmount;
    /**
     * Date when the bill was generated.
     */
    private LocalDate billDate;
}
