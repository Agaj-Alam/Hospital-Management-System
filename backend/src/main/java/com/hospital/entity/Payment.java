package com.hospital.entity;

import com.hospital.enums.PaymentMethod;
import com.hospital.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * ============================================================
 * PAYMENT ENTITY
 * ============================================================
 * 
 * Tracks payment for an appointment. Each appointment can have
 * exactly one payment record.
 * 
 * Relationships:
 * - @OneToOne -> Appointment
 */
@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The appointment this payment is for */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    /** Payment amount (should match doctor's consultation fee) */
    @Column(nullable = false)
    private Double amount;

    /** How the payment was made */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    /** Current payment status */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    /** Transaction reference ID (for online payments) */
    private String transactionId;

    /** When the payment was processed */
    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime transactionDate = LocalDateTime.now();
}
