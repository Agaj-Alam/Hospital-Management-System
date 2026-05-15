package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for displaying doctor information.
 * Flattens the Doctor + User + Department data into one response object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorDTO {

    private Long id;
    private Long userId;
    private String name;
    private String email;
    private String phone;
    private String specialization;
    private String qualification;
    private Integer experienceYears;
    private Double consultationFee;
    private String bio;
    private String openingTime;
    private String closingTime;
    private Integer maxBookingsPerDay;
    private String profileImage;
    private Long departmentId;
    private String departmentName;
    private boolean active;
}
