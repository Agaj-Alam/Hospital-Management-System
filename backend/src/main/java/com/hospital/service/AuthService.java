package com.hospital.service;

import com.hospital.dto.*;
import com.hospital.entity.*;
import com.hospital.enums.Role;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.*;
import com.hospital.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AUTH SERVICE — handles registration, login, and password operations.
 *
 * REGISTRATION FLOW:
 * 1. Check if email already exists
 * 2. Hash the password with BCrypt
 * 3. Create User entity with ROLE_PATIENT
 * 4. Create Patient profile
 * 5. Generate JWT token
 * 6. Return AuthResponse with token + user info
 *
 * LOGIN FLOW:
 * 1. AuthenticationManager verifies credentials
 * 2. If valid, generate JWT token
 * 3. Return AuthResponse with token + user info
 */
@Service
public class AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtTokenProvider tokenProvider;

    /** Register a new patient user */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if email is already taken
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        // Create user with hashed password
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // BCrypt hash
                .phone(request.getPhone())
                .role(Role.ROLE_PATIENT) // New registrations are always patients
                .build();
        user = userRepository.save(user);

        // Create corresponding patient profile
        Patient patient = Patient.builder().user(user).build();
        patientRepository.save(patient);

        // Generate JWT token for immediate login after registration
        String token = tokenProvider.generateTokenFromEmail(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    /** Authenticate user and return JWT token */
    public AuthResponse login(LoginRequest request) {
        // AuthenticationManager calls CustomUserDetailsService.loadUserByUsername()
        // then compares BCrypt hashes. Throws BadCredentialsException if wrong.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Generate JWT token from the authenticated user
        String token = tokenProvider.generateToken(authentication);

        // Fetch user details for the response
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    /** Change password for authenticated user */
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Update to new hashed password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
