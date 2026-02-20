package com.example.hospital.repository;

import com.example.hospital.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing Doctor entities.
 * <p>
 * Provides standard CRUD operations and can be extended with
 * custom queries to fetch doctors by specialization, email, or phone.
 * </p>
 */
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

}
