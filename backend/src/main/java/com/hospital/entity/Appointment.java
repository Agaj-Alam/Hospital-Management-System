package com.hospital.entity;

import com.hospital.enums.AppointmentStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * ============================================================
 * APPOINTMENT ENTITY
 * ============================================================
 * 
 * Core business entity — represents a patient's visit to a doctor.
 * 
 * Lifecycle: PENDING -> CONFIRMED -> COMPLETED
 *            PENDING -> CANCELLED (patient) / REJECTED (doctor)
 * 
 * Relationships:
 * - @ManyToOne -> Doctor  (many appointments per doctor)
 * - @ManyToOne -> Patient (many appointments per patient)
 * - @OneToOne  -> Payment (each appointment has one payment)
 * - @OneToMany -> Prescription (appointment can have multiple prescriptions)
 */
@Entity
@Table(name = "appointments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The doctor for this appointment */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /** The patient who booked this appointment */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    /** Date of the appointment */
    @Column(nullable = false)
    private LocalDate appointmentDate;

    /** Start time of the appointment slot (deprecated/optional in queue system) */
    @Column(nullable = true)
    private LocalTime appointmentTime;

    /** Queue number for the appointment on the given date */
    @Column(nullable = false)
    @Builder.Default
    private Integer queueNumber = 0;

    /**
     * Current status of the appointment.
     * Stored as string in DB for safety.
     */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.PENDING;

    /** Reason for visit / symptoms described by patient */
    @Column(length = 1000)
    private String reason;

    /** Doctor's notes after consultation */
    @Column(length = 2000)
    private String notes;

    /** Prescriptions written during this appointment */
    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Prescription> prescriptions;

    /** Payment associated with this appointment */
    @OneToOne(mappedBy = "appointment", cascade = CascadeType.ALL)
    @ToString.Exclude
    private Payment payment;
}
