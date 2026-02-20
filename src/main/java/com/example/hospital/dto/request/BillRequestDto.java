package com.example.hospital.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * Data Transfer Object for generating a bill.
 * <p>
 * Contains information required to create a bill for a patient,
 * including patient ID, appointment ID, consultation fee, and medicine fee.
 * </p>
 */
@Data
public class BillRequestDto {
    /**
     * ID of the patient for whom the bill is generated.
     */
    @NotNull(message = "PatientId is required")
    private Long patientId;
    /**
     * ID of the appointment associated with the bill.
     */

    @NotNull(message = "AppointmentId is required")
    private Long appointmentId;
    /**
     * Fee charged for the consultation.
     */

    @NotNull(message = "Consultation fee should not be blank")
    @Positive(message = "Consultation fee must be greater than 0")
    private Double consultationFee;
    /**
     * Fee charged for prescribed medicines.
     */

    @NotNull(message = "Medicine fee must not be blank")
    @Positive(message = "Medicine fee must be greater than 0")
    private Double medicineFee;


}
