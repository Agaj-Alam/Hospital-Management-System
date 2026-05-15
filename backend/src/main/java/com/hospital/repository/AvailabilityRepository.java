package com.hospital.repository;

import com.hospital.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.DayOfWeek;
import java.util.List;

/**
 * Availability Repository — manages doctor availability slots.
 */
@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    /** Find all availability slots for a doctor */
    List<Availability> findByDoctorId(Long doctorId);

    /** Find available slots for a doctor on a specific day */
    List<Availability> findByDoctorIdAndDayOfWeekAndAvailable(Long doctorId, DayOfWeek dayOfWeek, boolean available);

    /** Find all slots for a doctor on a specific day */
    List<Availability> findByDoctorIdAndDayOfWeek(Long doctorId, DayOfWeek dayOfWeek);

    /** Delete all availability for a doctor */
    void deleteByDoctorId(Long doctorId);
}
