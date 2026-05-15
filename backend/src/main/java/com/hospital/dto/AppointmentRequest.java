package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for booking an appointment.
 * Patient sends this to create a new appointment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequest {

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    @NotNull(message = "Appointment date is required")
    private String appointmentDate;  // format: "2024-12-25"

    // Appointment time is optional/deprecated in queue system
    private String appointmentTime;  // format: "09:00"

    private String reason;

    /** Payment method for the consultation fee */
    private String paymentMethod;
}
