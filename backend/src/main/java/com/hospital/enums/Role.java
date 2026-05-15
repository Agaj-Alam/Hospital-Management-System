package com.hospital.enums;

/**
 * Role enum defines the three user types in the system.
 * Used in:
 * - User entity: to assign role at registration
 * - JWT token: role is embedded as a claim
 * - Spring Security: for @PreAuthorize role checks
 * - Frontend: for role-based routing and UI rendering
 */
public enum Role {
    ROLE_ADMIN,    // Full system access - manage doctors, patients, departments
    ROLE_DOCTOR,   // Manage appointments, prescriptions, availability
    ROLE_PATIENT   // Book appointments, view records, make payments
}
