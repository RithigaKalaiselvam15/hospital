package com.example.hospital.repository;

import com.example.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing Patient entities.
 * <p>
 * Provides standard CRUD operations and can be extended with
 * custom queries to fetch patients by email, phone, or name.
 * </p>
 */
public interface PatientRepository extends JpaRepository<Patient, Long> {
}
