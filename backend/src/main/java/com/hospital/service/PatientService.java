package com.hospital.service;

import com.hospital.dto.*;
import com.hospital.entity.*;
import com.hospital.exception.*;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Patient Service — profile management and patient queries. */
@Service
public class PatientService {

    @Autowired private PatientRepository patientRepository;
    @Autowired private UserRepository userRepository;

    public PatientDTO getPatientByUserId(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        return toDTO(patient);
    }

    public List<PatientDTO> getAllPatients() {
        return patientRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public PatientDTO updateProfile(Long userId, PatientUpdateRequest req) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        User user = patient.getUser();

        if (req.getName() != null) user.setName(req.getName());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        userRepository.save(user);

        if (req.getDateOfBirth() != null) patient.setDateOfBirth(LocalDate.parse(req.getDateOfBirth()));
        if (req.getGender() != null) patient.setGender(req.getGender());
        if (req.getBloodGroup() != null) patient.setBloodGroup(req.getBloodGroup());
        if (req.getAddress() != null) patient.setAddress(req.getAddress());
        if (req.getEmergencyContactName() != null) patient.setEmergencyContactName(req.getEmergencyContactName());
        if (req.getEmergencyContactPhone() != null) patient.setEmergencyContactPhone(req.getEmergencyContactPhone());

        return toDTO(patientRepository.save(patient));
    }

    @Transactional
    public void updateProfileImage(Long userId, String base64Image) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        User user = patient.getUser();
        user.setProfileImage(base64Image);
        userRepository.save(user);
    }

    @Transactional
    public void togglePatientStatus(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        User user = patient.getUser();
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    private PatientDTO toDTO(Patient p) {
        return PatientDTO.builder()
                .id(p.getId()).userId(p.getUser().getId())
                .name(p.getUser().getName()).email(p.getUser().getEmail())
                .phone(p.getUser().getPhone())
                .dateOfBirth(p.getDateOfBirth() != null ? p.getDateOfBirth().toString() : null)
                .gender(p.getGender()).bloodGroup(p.getBloodGroup())
                .address(p.getAddress())
                .emergencyContactName(p.getEmergencyContactName())
                .emergencyContactPhone(p.getEmergencyContactPhone())
                .profileImage(p.getUser().getProfileImage())
                .active(p.getUser().isActive())
                .build();
    }
}
