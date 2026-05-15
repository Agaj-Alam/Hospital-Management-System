package com.hospital.entity;

import com.hospital.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * ============================================================
 * USER ENTITY - Base entity for all system users
 * ============================================================
 * 
 * This is the core authentication entity. Every person in the
 * system (admin, doctor, patient) has a User record.
 * 
 * Relationships:
 * - One User can be ONE Doctor (if role = ROLE_DOCTOR)
 * - One User can be ONE Patient (if role = ROLE_PATIENT)
 * 
 * Security:
 * - password is stored as BCrypt hash (never plain text)
 * - role determines access level via Spring Security
 * - active flag can be used to block/unblock users
 * 
 * @Entity    - Marks this class as a JPA entity (maps to DB table)
 * @Table     - Specifies the table name (users, not "user" which is reserved)
 * @Data      - Lombok: generates getters, setters, toString, equals, hashCode
 * @Builder   - Lombok: enables builder pattern for object creation
 * @NoArgsConstructor  - Lombok: generates no-args constructor (required by JPA)
 * @AllArgsConstructor - Lombok: generates all-args constructor
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * Primary key with auto-increment strategy.
     * GenerationType.IDENTITY lets the database handle ID generation.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full name of the user */
    @Column(nullable = false)
    private String name;

    /** 
     * Email serves as the username for authentication.
     * Must be unique across all users.
     */
    @Column(nullable = false, unique = true)
    private String email;

    /** 
     * BCrypt-hashed password.
     * Raw password is NEVER stored — only the hash.
     * BCrypt automatically handles salting.
     */
    @Column(nullable = false)
    private String password;

    /** Phone number for contact */
    private String phone;

    /**
     * Role determines what the user can do:
     * - ROLE_ADMIN:   manage everything
     * - ROLE_DOCTOR:  manage appointments, prescriptions
     * - ROLE_PATIENT: book appointments, view records
     * 
     * @Enumerated(STRING) stores the role name as text (not ordinal number)
     * This is safer — if you reorder enums, existing data won't break.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Profile image URL (optional) */
    private String profileImage;

    /** 
     * Active flag for soft-delete / blocking users.
     * Admin can set this to false to block a user.
     */
    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    /** When the account was created */
    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Last profile update timestamp */
    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    /**
     * JPA lifecycle callback — auto-updates the timestamp
     * before any UPDATE operation.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
