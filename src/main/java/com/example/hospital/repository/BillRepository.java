package com.example.hospital.repository;

import com.example.hospital.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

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
     * @param patientId the ID of the patient
     * @return a list of bills for the given patient
     */
    List<Bill> findByPatientId(Long patientId);

}
