package com.hospital.enums;

/**
 * Tracks the lifecycle of an appointment.
 * Flow: PENDING -> CONFIRMED -> COMPLETED
 *       PENDING -> CANCELLED (by patient)
 *       PENDING -> REJECTED  (by doctor)
 */
public enum AppointmentStatus {
    PENDING,     // Just booked, waiting for doctor confirmation
    CONFIRMED,   // Doctor accepted the appointment
    COMPLETED,   // Appointment finished
    CANCELLED,   // Cancelled by patient
    REJECTED     // Rejected by doctor
}
