package com.hospital.repository;

import com.hospital.entity.Payment;
import com.hospital.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Payment Repository — database operations for Payment entity.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Find payment by appointment ID */
    Optional<Payment> findByAppointmentId(Long appointmentId);

    /** Find payment by Razorpay Order ID (Transaction ID) */
    Optional<Payment> findByTransactionId(String transactionId);

    /** Find all payments for a patient (through appointments) */
    @Query("SELECT p FROM Payment p WHERE p.appointment.patient.id = :patientId ORDER BY p.transactionDate DESC")
    List<Payment> findByPatientId(Long patientId);

    /** Find payments by status */
    List<Payment> findByStatus(PaymentStatus status);

    /** Calculate total revenue (sum of completed payments) */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'COMPLETED'")
    Double calculateTotalRevenue();

    /** Find payments between dates */
    List<Payment> findByTransactionDateBetween(LocalDateTime start, LocalDateTime end);
}
