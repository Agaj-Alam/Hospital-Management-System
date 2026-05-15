package com.hospital.service;

import com.hospital.dto.*;
import com.hospital.entity.*;
import com.hospital.enums.*;
import com.hospital.exception.*;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/** Appointment Service — booking, status management, and queries. */
@Service
public class AppointmentService {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private NotificationService notificationService;

    /** Book a new appointment */
    @Transactional
    public AppointmentDTO bookAppointment(Long userId, AppointmentRequest req) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        Doctor doctor = doctorRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        LocalDate date = LocalDate.parse(req.getAppointmentDate());
        
        long currentBookings = appointmentRepository.countBookingsForDoctorOnDate(doctor.getId(), date);
        if (doctor.getMaxBookingsPerDay() != null && currentBookings >= doctor.getMaxBookingsPerDay()) {
            throw new BadRequestException("Doctor has reached maximum bookings for this date");
        }

        int queueNumber = (int) currentBookings + 1;

        Appointment appointment = Appointment.builder()
                .doctor(doctor).patient(patient)
                .appointmentDate(date)
                .appointmentTime(LocalTime.of(0, 0)) // Dummy time to satisfy old DB constraint
                .queueNumber(queueNumber)
                .reason(req.getReason()).status(AppointmentStatus.PENDING)
                .build();
        appointment = appointmentRepository.save(appointment);

        // Create payment record
        PaymentMethod method = req.getPaymentMethod() != null
                ? PaymentMethod.valueOf(req.getPaymentMethod()) : PaymentMethod.CASH;
        Payment payment = Payment.builder()
                .appointment(appointment)
                .amount(doctor.getConsultationFee())
                .paymentMethod(method)
                .status(PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        return toDTO(appointment);
    }

    /** Get appointments for a patient */
    public List<AppointmentDTO> getPatientAppointments(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return getAppointmentsByPatientId(patient.getId());
    }

    /** Get appointments by patient profile ID */
    public List<AppointmentDTO> getAppointmentsByPatientId(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentDateDesc(patientId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /** Get upcoming appointments for a patient */
    public List<AppointmentDTO> getUpcomingAppointments(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return appointmentRepository.findByPatientIdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                patient.getId(), LocalDate.now(),
                List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)
        ).stream().map(this::toDTO).collect(Collectors.toList());
    }

    /** Get appointments for a doctor */
    public List<AppointmentDTO> getDoctorAppointments(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateDesc(doctor.getId())
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /** Get today's appointments for a doctor */
    public List<AppointmentDTO> getTodayAppointments(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        return appointmentRepository.findByDoctorIdAndAppointmentDate(doctor.getId(), LocalDate.now())
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /** Update appointment status (doctor: accept/reject/complete) */
    @Transactional
    public AppointmentDTO updateStatus(Long appointmentId, String status, String notes) {
        Appointment apt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        apt.setStatus(AppointmentStatus.valueOf(status));
        if (notes != null) apt.setNotes(notes);

        // If completed, mark payment as completed
        if (status.equals("COMPLETED")) {
            paymentRepository.findByAppointmentId(appointmentId)
                    .ifPresent(p -> { p.setStatus(PaymentStatus.COMPLETED); paymentRepository.save(p); });
                    
            // Update queue numbers for subsequent appointments today
            List<Appointment> subsequent = appointmentRepository.findSubsequentAppointments(
                    apt.getDoctor().getId(), apt.getAppointmentDate(), apt.getQueueNumber());
            
            for (Appointment sub : subsequent) {
                int oldQueueNumber = sub.getQueueNumber();
                sub.setQueueNumber(oldQueueNumber - 1);
                appointmentRepository.save(sub);
                
                // Trigger notification if queue number enters the 20 threshold
                if (oldQueueNumber > 20 && sub.getQueueNumber() <= 20) {
                    notificationService.sendQueueNotification(
                            sub.getPatient().getUser().getEmail(),
                            sub.getPatient().getUser().getName(),
                            sub.getQueueNumber()
                    );
                }
            }
        }
        if (status.equals("CANCELLED") || status.equals("REJECTED")) {
            paymentRepository.findByAppointmentId(appointmentId)
                    .ifPresent(p -> { p.setStatus(PaymentStatus.REFUNDED); paymentRepository.save(p); });
                    
            // Update queue numbers for subsequent appointments today
            List<Appointment> subsequent = appointmentRepository.findSubsequentAppointments(
                    apt.getDoctor().getId(), apt.getAppointmentDate(), apt.getQueueNumber());
            
            for (Appointment sub : subsequent) {
                int oldQueueNumber = sub.getQueueNumber();
                sub.setQueueNumber(oldQueueNumber - 1);
                appointmentRepository.save(sub);
                
                // Trigger notification if queue number enters the 20 threshold
                if (oldQueueNumber > 20 && sub.getQueueNumber() <= 20) {
                    notificationService.sendQueueNotification(
                            sub.getPatient().getUser().getEmail(),
                            sub.getPatient().getUser().getName(),
                            sub.getQueueNumber()
                    );
                }
            }
        }

        return toDTO(appointmentRepository.save(apt));
    }

    /** Cancel appointment (patient) */
    @Transactional
    public AppointmentDTO cancelAppointment(Long userId, Long appointmentId) {
        Appointment apt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        if (!apt.getPatient().getId().equals(patient.getId())) {
            throw new BadRequestException("You can only cancel your own appointments");
        }
        return updateStatus(appointmentId, "CANCELLED", null);
    }

    /** Get all appointments (admin) */
    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    /** Get queue status for a doctor on a specific date */
    public Map<String, Object> getQueueStatus(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        long currentBookings = appointmentRepository.countBookingsForDoctorOnDate(doctorId, date);
        return Map.of(
                "currentBookings", currentBookings,
                "maxBookings", doctor.getMaxBookingsPerDay() != null ? doctor.getMaxBookingsPerDay() : 50
        );
    }

    /** Count unique patients for a doctor */
    public long countDoctorPatients(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        return appointmentRepository.countDistinctPatientsByDoctorId(doctor.getId());
    }

    private AppointmentDTO toDTO(Appointment a) {
        String paymentStatus = paymentRepository.findByAppointmentId(a.getId())
                .map(p -> p.getStatus().name()).orElse("UNKNOWN");
        return AppointmentDTO.builder()
                .id(a.getId())
                .doctorId(a.getDoctor().getId()).doctorName(a.getDoctor().getUser().getName())
                .doctorSpecialization(a.getDoctor().getSpecialization())
                .patientId(a.getPatient().getId()).patientName(a.getPatient().getUser().getName())
                .appointmentDate(a.getAppointmentDate().toString())
                .appointmentTime(a.getAppointmentTime() != null ? a.getAppointmentTime().toString() : null)
                .queueNumber(a.getQueueNumber())
                .status(a.getStatus().name()).reason(a.getReason()).notes(a.getNotes())
                .consultationFee(a.getDoctor().getConsultationFee())
                .paymentStatus(paymentStatus)
                .build();
    }
}
