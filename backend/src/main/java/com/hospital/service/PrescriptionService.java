package com.hospital.service;

import com.hospital.dto.*;
import com.hospital.entity.*;
import com.hospital.exception.*;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {
    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private AppointmentRepository appointmentRepository;

    public List<PrescriptionDTO> getByAppointment(Long appointmentId) {
        return prescriptionRepository.findByAppointmentId(appointmentId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<PrescriptionDTO> getByPatient(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<PrescriptionDTO> getByPatientUserId(Long userId) {
        com.hospital.entity.Patient patient = appointmentRepository.findAll().stream()
                .filter(a -> a.getPatient().getUser().getId().equals(userId))
                .map(Appointment::getPatient).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return getByPatient(patient.getId());
    }

    @Transactional
    public PrescriptionDTO addPrescription(PrescriptionRequest req) {
        Appointment apt = appointmentRepository.findById(req.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        Prescription p = Prescription.builder()
                .appointment(apt).medication(req.getMedication())
                .dosage(req.getDosage()).duration(req.getDuration())
                .instructions(req.getInstructions()).build();
        return toDTO(prescriptionRepository.save(p));
    }

    private PrescriptionDTO toDTO(Prescription p) {
        return PrescriptionDTO.builder()
                .id(p.getId()).appointmentId(p.getAppointment().getId())
                .doctorName(p.getAppointment().getDoctor().getUser().getName())
                .patientName(p.getAppointment().getPatient().getUser().getName())
                .medication(p.getMedication()).dosage(p.getDosage())
                .duration(p.getDuration()).instructions(p.getInstructions())
                .prescriptionDate(p.getPrescriptionDate().toString()).build();
    }
}
