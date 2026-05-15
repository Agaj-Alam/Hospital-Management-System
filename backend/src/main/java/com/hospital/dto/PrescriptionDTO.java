package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for prescription data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionDTO {

    private Long id;
    private Long appointmentId;
    private String doctorName;
    private String patientName;
    private String medication;
    private String dosage;
    private String duration;
    private String instructions;
    private String prescriptionDate;
}
