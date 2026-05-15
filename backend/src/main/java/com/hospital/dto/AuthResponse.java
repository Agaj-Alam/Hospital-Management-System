package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ============================================================
 * AUTH RESPONSE DTO
 * ============================================================
 * 
 * Returned after successful login/registration.
 * Contains the JWT token and user details.
 * 
 * The frontend stores this response:
 * - token -> localStorage (sent with every API request)
 * - user details -> Redux store (for UI rendering)
 * 
 * IMPORTANT: Never include the password in response DTOs!
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    /** JWT token — frontend sends this in Authorization header */
    private String token;

    /** Token type — always "Bearer" for JWT */
    @Builder.Default
    private String tokenType = "Bearer";

    /** User's database ID */
    private Long userId;

    /** User's full name */
    private String name;

    /** User's email */
    private String email;

    /** User's role (ROLE_ADMIN, ROLE_DOCTOR, ROLE_PATIENT) */
    private String role;
}
