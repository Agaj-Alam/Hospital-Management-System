package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for displaying appointment details.
 * Combines appointment data with doctor and patient names.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDTO {

    private Long id;
    private Long doctorId;
    private String doctorName;
    private String doctorSpecialization;
    private Long patientId;
    private String patientName;
    private String appointmentDate;
    private String appointmentTime;
    private Integer queueNumber;
    private String status;
    private String reason;
    private String notes;
    private Double consultationFee;
    private String paymentStatus;
}
