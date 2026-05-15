package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating availability slots.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityRequest {

    @NotBlank(message = "Day of week is required")
    private String dayOfWeek;  // e.g., "MONDAY"

    @NotBlank(message = "Start time is required")
    private String startTime;  // e.g., "09:00"

    @NotBlank(message = "End time is required")
    private String endTime;    // e.g., "09:30"

    @NotNull(message = "Available status is required")
    private Boolean available;
}
