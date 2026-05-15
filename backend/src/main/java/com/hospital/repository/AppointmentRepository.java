package com.hospital.repository;

import com.hospital.entity.Appointment;
import com.hospital.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Appointment Repository — complex queries for appointment management.
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** Find all appointments for a specific patient */
    List<Appointment> findByPatientIdOrderByAppointmentDateDesc(Long patientId);

    /** Find all appointments for a specific doctor */
    List<Appointment> findByDoctorIdOrderByAppointmentDateDesc(Long doctorId);

    /** Find today's appointments for a doctor */
    List<Appointment> findByDoctorIdAndAppointmentDate(Long doctorId, LocalDate date);

    /** Find appointments by status */
    List<Appointment> findByStatus(AppointmentStatus status);

    /** Find appointments by doctor and status */
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status);

    /** Count appointments by status (for dashboard stats) */
    long countByStatus(AppointmentStatus status);

    /** Count appointments for a specific doctor */
    long countByDoctorId(Long doctorId);

    /** Find upcoming appointments for a patient */
    List<Appointment> findByPatientIdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            Long patientId, LocalDate date, List<AppointmentStatus> statuses);

    /** Count total bookings for a doctor on a specific date (excluding cancelled/rejected) */
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.appointmentDate = :date AND a.status NOT IN ('CANCELLED', 'REJECTED')")
    long countBookingsForDoctorOnDate(@Param("doctorId") Long doctorId,
                                      @Param("date") LocalDate date);

    /** Find appointments for a doctor on a given date with queueNumber greater than X */
    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.appointmentDate = :date AND a.queueNumber > :queueNumber " +
           "AND a.status IN ('PENDING', 'CONFIRMED') ORDER BY a.queueNumber ASC")
    List<Appointment> findSubsequentAppointments(@Param("doctorId") Long doctorId,
                                                 @Param("date") LocalDate date,
                                                 @Param("queueNumber") Integer queueNumber);

    /** Find appointments between dates (for reports) */
    List<Appointment> findByAppointmentDateBetween(LocalDate startDate, LocalDate endDate);

    /** Count unique patients for a doctor */
    @Query("SELECT COUNT(DISTINCT a.patient.id) FROM Appointment a WHERE a.doctor.id = :doctorId")
    long countDistinctPatientsByDoctorId(@Param("doctorId") Long doctorId);
}
