package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * ============================================================
 * AVAILABILITY ENTITY
 * ============================================================
 * 
 * Defines when a doctor is available for appointments.
 * Each record represents one time slot on a specific day of the week.
 * 
 * Example: Dr. Smith is available Monday 9:00-9:30, Monday 9:30-10:00, etc.
 * 
 * Relationships:
 * - @ManyToOne -> Doctor (each slot belongs to one doctor)
 */
@Entity
@Table(name = "availability")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Availability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Which doctor this slot belongs to */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /** Day of the week (MONDAY, TUESDAY, etc.) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    /** Slot start time */
    @Column(nullable = false)
    private LocalTime startTime;

    /** Slot end time */
    @Column(nullable = false)
    private LocalTime endTime;

    /** Whether this slot is currently available for booking */
    @Builder.Default
    @Column(nullable = false)
    private boolean available = true;
}
