package com.hospital.repository;

import com.hospital.entity.Doctor;
import com.hospital.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Doctor Repository — provides database operations for Doctor entity.
 */
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    /** Find doctor by their linked user ID */
    Optional<Doctor> findByUserId(Long userId);

    /** Find all doctors in a specific department */
    List<Doctor> findByDepartment(Department department);

    /** Find all doctors by department ID */
    List<Doctor> findByDepartmentId(Long departmentId);

    /** Search doctors by specialization (case-insensitive partial match) */
    List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);

    /** Find doctors by user name (case-insensitive partial match) */
    List<Doctor> findByUserNameContainingIgnoreCase(String name);

    /** Check if a user already has a doctor profile */
    boolean existsByUserId(Long userId);
}
