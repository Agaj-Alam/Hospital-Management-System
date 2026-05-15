package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/**
 * ============================================================
 * PATIENT ENTITY
 * ============================================================
 * 
 * Stores patient-specific medical/personal information.
 * Links to User entity for authentication.
 * 
 * Relationships:
 * - @OneToOne -> User (each patient IS a user)
 * - Patient has many Appointments (mapped in Appointment entity)
 */
@Entity
@Table(name = "patients")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Link to the User entity for auth data */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** Date of birth for age calculation */
    private LocalDate dateOfBirth;

    /** Gender: Male, Female, Other */
    private String gender;

    /** Blood group (e.g., A+, B-, O+) */
    private String bloodGroup;

    /** Full address */
    @Column(length = 500)
    private String address;

    /** Emergency contact name */
    private String emergencyContactName;

    /** Emergency contact phone */
    private String emergencyContactPhone;
}
