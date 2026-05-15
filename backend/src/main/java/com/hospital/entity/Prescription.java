package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/**
 * ============================================================
 * PRESCRIPTION ENTITY
 * ============================================================
 * 
 * Stores medication details prescribed during an appointment.
 * A single appointment can have multiple prescriptions
 * (e.g., multiple medications).
 * 
 * Relationships:
 * - @ManyToOne -> Appointment
 */
@Entity
@Table(name = "prescriptions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The appointment this prescription belongs to */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    /** Name of the medication */
    @Column(nullable = false)
    private String medication;

    /** Dosage instructions (e.g., "500mg twice daily") */
    @Column(nullable = false)
    private String dosage;

    /** Duration (e.g., "7 days", "2 weeks") */
    private String duration;

    /** Additional instructions or warnings */
    @Column(length = 1000)
    private String instructions;

    /** Date the prescription was written */
    @Builder.Default
    @Column(nullable = false)
    private LocalDate prescriptionDate = LocalDate.now();
}
