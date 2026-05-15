package com.hospital.repository;

import com.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Patient Repository — database operations for Patient entity.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** Find patient by their linked user ID */
    Optional<Patient> findByUserId(Long userId);

    /** Check if a user already has a patient profile */
    boolean existsByUserId(Long userId);
}
