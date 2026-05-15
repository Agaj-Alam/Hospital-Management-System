package com.hospital.controller;

import com.hospital.dto.*;
import com.hospital.entity.User;
import com.hospital.repository.UserRepository;
import com.hospital.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

/** Patient Controller — all endpoints require ROLE_PATIENT. */
@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private PrescriptionService prescriptionService;
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private UserRepository userRepository;

    private Long getUserId(UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return user.getId();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        var upcoming = appointmentService.getUpcomingAppointments(userId);
        var profile = patientService.getPatientByUserId(userId);
        return ResponseEntity.ok(java.util.Map.of("profile", profile, "upcomingAppointments", upcoming));
    }

    @GetMapping("/profile")
    public ResponseEntity<PatientDTO> getProfile(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(patientService.getPatientByUserId(getUserId(ud)));
    }

    @PutMapping("/profile")
    public ResponseEntity<PatientDTO> updateProfile(
            @AuthenticationPrincipal UserDetails ud,
            @RequestBody PatientUpdateRequest request) {
        return ResponseEntity.ok(patientService.updateProfile(getUserId(ud), request));
    }

    @PutMapping("/profile/image")
    public ResponseEntity<Void> uploadProfileImage(
            @AuthenticationPrincipal UserDetails ud,
            @RequestBody java.util.Map<String, String> body) {
        patientService.updateProfileImage(getUserId(ud), body.get("image"));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/appointments")
    public ResponseEntity<?> bookAppointment(
            @AuthenticationPrincipal UserDetails ud,
            @Valid @RequestBody AppointmentRequest request) {
        try {
            return ResponseEntity.ok(appointmentService.bookAppointment(getUserId(ud), request));
        } catch (Throwable e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(java.util.Map.of("error", e.getClass().getName() + ": " + e.getMessage()));
        }
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAppointments(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(appointmentService.getPatientAppointments(getUserId(ud)));
    }

    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<AppointmentDTO> cancelAppointment(
            @AuthenticationPrincipal UserDetails ud, @PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.cancelAppointment(getUserId(ud), id));
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentDTO>> getPayments(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(paymentService.getPatientPayments(getUserId(ud)));
    }

    @GetMapping("/prescriptions")
    public ResponseEntity<List<PrescriptionDTO>> getPrescriptions(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(prescriptionService.getByPatientUserId(getUserId(ud)));
    }

    @PostMapping("/payments/{appointmentId}/create-order")
    public ResponseEntity<?> createRazorpayOrder(
            @AuthenticationPrincipal UserDetails ud, @PathVariable Long appointmentId) {
        try {
            String orderJson = paymentService.createRazorpayOrder(appointmentId);
            return ResponseEntity.ok(orderJson);
        } catch (Throwable e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(java.util.Map.of("error", e.getClass().getName() + ": " + e.getMessage()));
        }
    }

    @PostMapping("/payments/verify")
    public ResponseEntity<java.util.Map<String, Boolean>> verifyRazorpayPayment(
            @AuthenticationPrincipal UserDetails ud, @RequestBody java.util.Map<String, String> payload) {
        boolean isValid = paymentService.verifyRazorpayPayment(payload);
        return ResponseEntity.ok(java.util.Map.of("success", isValid));
    }
}
