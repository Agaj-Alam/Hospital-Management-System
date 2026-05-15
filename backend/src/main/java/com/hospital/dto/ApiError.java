package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Standard API error response DTO.
 * Used by GlobalExceptionHandler to return consistent error responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiError {

    private int status;
    private String message;
    private String details;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
