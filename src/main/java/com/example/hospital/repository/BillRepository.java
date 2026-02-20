package com.example.hospital.repository;

import com.example.hospital.entity.Bill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing Bill entities.
 * <p>
 * Provides CRUD operations as well as custom queries to fetch bills
 * based on patient or other future criteria.
 * </p>
 */

public interface BillRepository extends JpaRepository<Bill, Long> {
    /**
     * Fetches all bills associated with a specific patient.
     *
     * @param patientId the ID of the patient
     * @return a list of bills for the given patient
     */
    Page<Bill> findByPatientId(Long patientId, Pageable pageable);

    /**
     * Checks whether a bill exists for a specific appointment.
     *
     * <p>
     * This is typically used to prevent duplicate bill generation
     * for the same appointment.
     * </p>
     *
     * @param appointmentId the unique identifier of the appointment
     * @return {@code true} if a bill already exists for the given appointment,
     * otherwise {@code false}
     */
    boolean existsByAppointmentId(Long appointmentId);

}
