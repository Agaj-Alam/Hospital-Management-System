package com.hospital.enums;

/**
 * Payment status for tracking transaction state.
 */
public enum PaymentStatus {
    PENDING,     // Payment initiated but not completed
    COMPLETED,   // Payment successful
    FAILED,      // Payment failed
    REFUNDED     // Payment refunded (e.g., after cancellation)
}
