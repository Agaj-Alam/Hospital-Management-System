package com.hospital.controller;

import com.hospital.dto.*;
import com.hospital.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Public Controller — no authentication required. */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired private DoctorService doctorService;
    @Autowired private DepartmentService departmentService;
    @Autowired private AvailabilityService availabilityService;
    @Autowired private AppointmentService appointmentService;

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorDTO>> getDoctors(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId) {
        if (search != null) return ResponseEntity.ok(doctorService.searchDoctors(search, true));
        if (departmentId != null) return ResponseEntity.ok(doctorService.getDoctorsByDepartment(departmentId, true));
        return ResponseEntity.ok(doctorService.getAllDoctors(true));
    }

    @GetMapping("/doctors/{id}")
    public ResponseEntity<DoctorDTO> getDoctor(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentDTO>> getDepartments() {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    @GetMapping("/doctors/{id}/availability")
    public ResponseEntity<List<AvailabilityDTO>> getDoctorAvailability(
            @PathVariable Long id, @RequestParam(required = false) String dayOfWeek) {
        if (dayOfWeek != null) return ResponseEntity.ok(availabilityService.getAvailableSlots(id, dayOfWeek));
        return ResponseEntity.ok(availabilityService.getDoctorAvailability(id));
    }

    @GetMapping("/doctors/{id}/queue-status")
    public ResponseEntity<java.util.Map<String, Object>> getQueueStatus(
            @PathVariable Long id, @RequestParam String date) {
        return ResponseEntity.ok(appointmentService.getQueueStatus(id, java.time.LocalDate.parse(date)));
    }
}
