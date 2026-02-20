package com.example.hospital.repository;

import com.example.hospital.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

/**
 * Repository interface for managing Patient entities.
 * <p>
 * Provides standard CRUD operations and can be extended with
 * custom queries to fetch patients by email, phone, or name.
 * </p>
 */
public interface PatientRepository extends JpaRepository<Patient, Long> {
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    Page<Patient> findAll(Pageable pageable);
}
