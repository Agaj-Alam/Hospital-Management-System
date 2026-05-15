package com.hospital.controller;

import com.hospital.dto.*;
import com.hospital.enums.AppointmentStatus;
import com.hospital.enums.Role;
import com.hospital.repository.*;
import com.hospital.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Admin Controller — all endpoints require ROLE_ADMIN. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private DoctorService doctorService;
    @Autowired private PatientService patientService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private DepartmentService departmentService;
    @Autowired private PaymentService paymentService;
    @Autowired private UserRepository userRepository;
    @Autowired private AppointmentRepository appointmentRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> dashboard() {
        return ResponseEntity.ok(DashboardStats.builder()
                .totalDoctors(userRepository.countByRole(Role.ROLE_DOCTOR))
                .totalPatients(userRepository.countByRole(Role.ROLE_PATIENT))
                .totalAppointments(appointmentRepository.count())
                .pendingAppointments(appointmentRepository.countByStatus(AppointmentStatus.PENDING))
                .completedAppointments(appointmentRepository.countByStatus(AppointmentStatus.COMPLETED))
                .todayAppointments(appointmentRepository.findByAppointmentDateBetween(LocalDate.now(), LocalDate.now()).size())
                .totalRevenue(paymentService.getTotalRevenue())
                .totalDepartments(departmentService.getAllDepartments().size())
                .build());
    }

    // ── Doctor Management ──
    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorDTO>> getDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors(false));
    }

    @PostMapping("/doctors")
    public ResponseEntity<DoctorDTO> addDoctor(@Valid @RequestBody DoctorCreateRequest req) {
        return ResponseEntity.ok(doctorService.createDoctor(req));
    }

    @PutMapping("/doctors/{id}")
    public ResponseEntity<DoctorDTO> updateDoctor(@PathVariable Long id, @RequestBody DoctorCreateRequest req) {
        return ResponseEntity.ok(doctorService.updateDoctor(id, req));
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/doctors/{id}/remove")
    public ResponseEntity<Void> removeDoctor(@PathVariable Long id) {
        doctorService.removeDoctor(id); return ResponseEntity.noContent().build();
    }

    @PutMapping("/doctors/{id}/image")
    public ResponseEntity<Void> uploadDoctorImage(@PathVariable Long id, @RequestBody Map<String, String> body) {
        doctorService.updateProfileImage(id, body.get("image"));
        return ResponseEntity.ok().build();
    }

    // ── Department Management ──
    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentDTO>> getDepartments() {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    @PostMapping("/departments")
    public ResponseEntity<DepartmentDTO> addDepartment(@RequestBody DepartmentDTO dto) {
        return ResponseEntity.ok(departmentService.createDepartment(dto));
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<DepartmentDTO> updateDepartment(@PathVariable Long id, @RequestBody DepartmentDTO dto) {
        return ResponseEntity.ok(departmentService.updateDepartment(id, dto));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id); return ResponseEntity.noContent().build();
    }

    // ── Patient Management ──
    @GetMapping("/patients")
    public ResponseEntity<List<PatientDTO>> getPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @PutMapping("/patients/{id}/status")
    public ResponseEntity<Void> togglePatientStatus(@PathVariable Long id) {
        patientService.togglePatientStatus(id); return ResponseEntity.ok().build();
    }

    // ── Appointments & Payments ──
    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentDTO>> getPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/reports")
    public ResponseEntity<?> getReports() {
        return ResponseEntity.ok(Map.of(
                "totalRevenue", paymentService.getTotalRevenue(),
                "totalAppointments", appointmentRepository.count(),
                "completedAppointments", appointmentRepository.countByStatus(AppointmentStatus.COMPLETED),
                "cancelledAppointments", appointmentRepository.countByStatus(AppointmentStatus.CANCELLED)
        ));
    }
}
