package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating a doctor profile.
 * Admin uses this to add new doctors to the system.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorCreateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    private String phone;

    @NotBlank(message = "Specialization is required")
    private String specialization;

    private String qualification;
    private Integer experienceYears;

    @NotNull(message = "Consultation fee is required")
    private Double consultationFee;

    private String bio;

    private String openingTime;
    private String closingTime;
    private Integer maxBookingsPerDay;

    @NotNull(message = "Department is required")
    private Long departmentId;
}
