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
import java.util.Map;

/** Doctor Controller — all endpoints require ROLE_DOCTOR. */
@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    @Autowired private AppointmentService appointmentService;
    @Autowired private AvailabilityService availabilityService;
    @Autowired private PrescriptionService prescriptionService;
    @Autowired private DoctorService doctorService;
    @Autowired private UserRepository userRepository;

    private Long getUserId(UserDetails ud) {
        return userRepository.findByEmail(ud.getUsername()).orElseThrow().getId();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(@AuthenticationPrincipal UserDetails ud) {
        Long userId = getUserId(ud);
        return ResponseEntity.ok(Map.of(
                "todayAppointments", appointmentService.getTodayAppointments(userId),
                "totalPatients", appointmentService.countDoctorPatients(userId),
                "profile", doctorService.getDoctorByUserId(userId)
        ));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAppointments(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(appointmentService.getDoctorAppointments(getUserId(ud)));
    }

    @GetMapping("/appointments/today")
    public ResponseEntity<List<AppointmentDTO>> getTodayAppointments(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(appointmentService.getTodayAppointments(getUserId(ud)));
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<AppointmentDTO> updateStatus(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, body.get("status"), body.get("notes")));
    }

    @GetMapping("/availability")
    public ResponseEntity<List<AvailabilityDTO>> getAvailability(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(availabilityService.getMyAvailability(getUserId(ud)));
    }

    @PutMapping("/profile")
    public ResponseEntity<DoctorDTO> updateProfile(
            @AuthenticationPrincipal UserDetails ud, @RequestBody DoctorCreateRequest req) {
        DoctorDTO doctor = doctorService.getDoctorByUserId(getUserId(ud));
        return ResponseEntity.ok(doctorService.updateDoctor(doctor.getId(), req));
    }

    @PostMapping("/availability")
    public ResponseEntity<AvailabilityDTO> addSlot(
            @AuthenticationPrincipal UserDetails ud, @Valid @RequestBody AvailabilityRequest req) {
        return ResponseEntity.ok(availabilityService.addSlot(getUserId(ud), req));
    }

    @PutMapping("/availability/{id}")
    public ResponseEntity<AvailabilityDTO> updateSlot(
            @PathVariable Long id, @Valid @RequestBody AvailabilityRequest req) {
        return ResponseEntity.ok(availabilityService.updateSlot(id, req));
    }

    @DeleteMapping("/availability/{id}")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long id) {
        availabilityService.deleteSlot(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/prescriptions")
    public ResponseEntity<PrescriptionDTO> addPrescription(@Valid @RequestBody PrescriptionRequest req) {
        return ResponseEntity.ok(prescriptionService.addPrescription(req));
    }

    @GetMapping("/patients/{patientId}/history")
    public ResponseEntity<Map<String, Object>> getPatientHistory(@PathVariable Long patientId) {
        return ResponseEntity.ok(Map.of(
                "prescriptions", prescriptionService.getByPatient(patientId),
                "appointments", appointmentService.getAppointmentsByPatientId(patientId)
        ));
    }
}
