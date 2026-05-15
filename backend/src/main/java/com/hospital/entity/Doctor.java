package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * ============================================================
 * DOCTOR ENTITY
 * ============================================================
 * 
 * Stores doctor-specific information. Links to User entity
 * for authentication data (email, password, role).
 * 
 * Relationships:
 * - @OneToOne  -> User      (each doctor IS a user)
 * - @ManyToOne -> Department (each doctor belongs to one department)
 * - Doctor has many Appointments (mapped in Appointment entity)
 * - Doctor has many Availability slots (mapped in Availability entity)
 */
@Entity
@Table(name = "doctors")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * One-to-one link to the User entity.
     * @JoinColumn creates a foreign key column "user_id" in doctors table.
     * This doctor's login credentials are in the linked User record.
     */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** Medical specialization (e.g., "Cardiologist", "Neurologist") */
    @Column(nullable = false)
    private String specialization;

    /** Educational qualification (e.g., "MBBS, MD") */
    private String qualification;

    /** Years of professional experience */
    private Integer experienceYears;

    /** Fee charged per consultation (in currency units) */
    @Column(nullable = false)
    private Double consultationFee;

    /** Short bio or description about the doctor */
    @Column(length = 1000)
    private String bio;

    /** Daily opening time for appointments */
    @Column(name = "opening_time")
    private java.time.LocalTime openingTime;

    /** Daily closing time for appointments */
    @Column(name = "closing_time")
    private java.time.LocalTime closingTime;

    /** Maximum number of appointments this doctor accepts per day */
    @Column(name = "max_bookings_per_day")
    @Builder.Default
    private Integer maxBookingsPerDay = 50;

    /**
     * Many-to-one relationship with Department.
     * Multiple doctors can belong to the same department.
     * FetchType.EAGER = department data is loaded immediately with doctor.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;
}
