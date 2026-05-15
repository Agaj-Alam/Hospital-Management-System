package com.hospital.service;

import com.hospital.dto.*;
import com.hospital.entity.*;
import com.hospital.enums.Role;
import com.hospital.exception.*;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Doctor Service — handles doctor CRUD, search, and profile management.
 */
@Service
public class DoctorService {

    @Autowired private DoctorRepository doctorRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private AvailabilityRepository availabilityRepository;

    /** Get all doctors as DTOs (filtered by active status if requested) */
    public List<DoctorDTO> getAllDoctors(boolean activeOnly) {
        return doctorRepository.findAll().stream()
                .filter(d -> !activeOnly || d.getUser().isActive())
                .map(this::toDTO).collect(Collectors.toList());
    }

    /** Get doctor by ID */
    public DoctorDTO getDoctorById(Long id) {
        return toDTO(doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id)));
    }

    /** Get doctor by user ID */
    public DoctorDTO getDoctorByUserId(Long userId) {
        return toDTO(doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found")));
    }

    /** Search doctors by name or specialization */
    public List<DoctorDTO> searchDoctors(String query, boolean activeOnly) {
        List<Doctor> byName = doctorRepository.findByUserNameContainingIgnoreCase(query);
        List<Doctor> bySpec = doctorRepository.findBySpecializationContainingIgnoreCase(query);
        byName.addAll(bySpec);
        return byName.stream().distinct()
                .filter(d -> !activeOnly || d.getUser().isActive())
                .map(this::toDTO).collect(Collectors.toList());
    }

    /** Get doctors by department */
    public List<DoctorDTO> getDoctorsByDepartment(Long departmentId, boolean activeOnly) {
        return doctorRepository.findByDepartmentId(departmentId).stream()
                .filter(d -> !activeOnly || d.getUser().isActive())
                .map(this::toDTO).collect(Collectors.toList());
    }

    /** Create a new doctor (admin only) */
    @Transactional
    public DoctorDTO createDoctor(DoctorCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        Department dept = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        // Create user account for the doctor
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.ROLE_DOCTOR)
                .build();
        user = userRepository.save(user);

        // Create doctor profile
        Doctor doctor = Doctor.builder()
                .user(user)
                .specialization(request.getSpecialization())
                .qualification(request.getQualification())
                .experienceYears(request.getExperienceYears())
                .consultationFee(request.getConsultationFee())
                .bio(request.getBio())
                .department(dept)
                .openingTime(request.getOpeningTime() != null ? java.time.LocalTime.parse(request.getOpeningTime()) : java.time.LocalTime.of(9, 0))
                .closingTime(request.getClosingTime() != null ? java.time.LocalTime.parse(request.getClosingTime()) : java.time.LocalTime.of(17, 0))
                .maxBookingsPerDay(request.getMaxBookingsPerDay() != null ? request.getMaxBookingsPerDay() : 50)
                .build();
        return toDTO(doctorRepository.save(doctor));
    }

    /** Update doctor profile */
    @Transactional
    public DoctorDTO updateDoctor(Long id, DoctorCreateRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        User user = doctor.getUser();
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        userRepository.save(user);

        if (request.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            doctor.setDepartment(dept);
        }

        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setConsultationFee(request.getConsultationFee());
        doctor.setBio(request.getBio());
        
        if (request.getOpeningTime() != null) doctor.setOpeningTime(java.time.LocalTime.parse(request.getOpeningTime()));
        if (request.getClosingTime() != null) doctor.setClosingTime(java.time.LocalTime.parse(request.getClosingTime()));
        if (request.getMaxBookingsPerDay() != null) doctor.setMaxBookingsPerDay(request.getMaxBookingsPerDay());

        return toDTO(doctorRepository.save(doctor));
    }

    /** Deactivate doctor (Soft Delete) */
    @Transactional
    public void deleteDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        User user = doctor.getUser();
        user.setActive(false);
        userRepository.save(user);
    }

    /** Remove doctor completely (Hard Delete) */
    @Transactional
    public void removeDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        
        // 1. Find all appointments for this doctor
        List<Appointment> appointments = appointmentRepository.findByDoctorIdOrderByAppointmentDateDesc(doctor.getId());
        
        // 2. Delete all payments associated with these appointments
        for (Appointment apt : appointments) {
            paymentRepository.findByAppointmentId(apt.getId())
                .ifPresent(p -> paymentRepository.delete(p));
        }
        
        // 3. Delete all appointments
        appointmentRepository.deleteAll(appointments);
        
        // 4. Delete all availability slots
        List<Availability> slots = availabilityRepository.findByDoctorId(doctor.getId());
        availabilityRepository.deleteAll(slots);
        
        // 5. Delete doctor and user
        doctorRepository.delete(doctor);
        userRepository.delete(doctor.getUser());
    }

    /** Update doctor profile image */
    @Transactional
    public void updateProfileImage(Long id, String base64Image) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        User user = doctor.getUser();
        user.setProfileImage(base64Image);
        userRepository.save(user);
    }

    /** Convert Doctor entity to DoctorDTO */
    private DoctorDTO toDTO(Doctor doctor) {
        return DoctorDTO.builder()
                .id(doctor.getId())
                .userId(doctor.getUser().getId())
                .name(doctor.getUser().getName())
                .email(doctor.getUser().getEmail())
                .phone(doctor.getUser().getPhone())
                .specialization(doctor.getSpecialization())
                .qualification(doctor.getQualification())
                .experienceYears(doctor.getExperienceYears())
                .consultationFee(doctor.getConsultationFee())
                .bio(doctor.getBio())
                .openingTime(doctor.getOpeningTime() != null ? doctor.getOpeningTime().toString() : null)
                .closingTime(doctor.getClosingTime() != null ? doctor.getClosingTime().toString() : null)
                .maxBookingsPerDay(doctor.getMaxBookingsPerDay())
                .profileImage(doctor.getUser().getProfileImage())
                .departmentId(doctor.getDepartment() != null ? doctor.getDepartment().getId() : null)
                .departmentName(doctor.getDepartment() != null ? doctor.getDepartment().getName() : null)
                .active(doctor.getUser().isActive())
                .build();
    }
}
