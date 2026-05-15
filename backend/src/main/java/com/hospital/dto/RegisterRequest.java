package com.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ============================================================
 * REGISTRATION REQUEST DTO
 * ============================================================
 * 
 * DTO (Data Transfer Object) for user registration.
 * 
 * WHY DTOs?
 * - We don't want to expose entity structure to the API consumer
 * - We can validate input before it reaches the service layer
 * - We can shape the data differently than the entity
 * 
 * Validation annotations:
 * - @NotBlank: field must not be null, empty, or whitespace
 * - @Email: must be a valid email format
 * - @Size: constrains string length
 * 
 * These are checked when @Valid is used in controller methods.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String phone;
}
