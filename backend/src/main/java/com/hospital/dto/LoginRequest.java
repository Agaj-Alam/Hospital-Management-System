package com.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ============================================================
 * LOGIN REQUEST DTO
 * ============================================================
 * 
 * Contains the credentials sent by the user during login.
 * The AuthController receives this, validates it, and passes
 * it to the AuthService which:
 * 1. Finds the user by email
 * 2. Verifies the password against the BCrypt hash
 * 3. Generates a JWT token
 * 4. Returns an AuthResponse with the token
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
