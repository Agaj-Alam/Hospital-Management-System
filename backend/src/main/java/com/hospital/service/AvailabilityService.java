package com.hospital.service;

import com.hospital.dto.*;
import com.hospital.entity.*;
import com.hospital.exception.*;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    @Autowired private AvailabilityRepository availabilityRepository;
    @Autowired private DoctorRepository doctorRepository;

    public List<AvailabilityDTO> getDoctorAvailability(Long doctorId) {
        return availabilityRepository.findByDoctorId(doctorId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<AvailabilityDTO> getMyAvailability(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        return getDoctorAvailability(doctor.getId());
    }

    public List<AvailabilityDTO> getAvailableSlots(Long doctorId, String dayOfWeek) {
        DayOfWeek day = DayOfWeek.valueOf(dayOfWeek.toUpperCase());
        return availabilityRepository.findByDoctorIdAndDayOfWeekAndAvailable(doctorId, day, true)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public AvailabilityDTO addSlot(Long userId, AvailabilityRequest req) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        Availability slot = Availability.builder()
                .doctor(doctor)
                .dayOfWeek(DayOfWeek.valueOf(req.getDayOfWeek().toUpperCase()))
                .startTime(LocalTime.parse(req.getStartTime()))
                .endTime(LocalTime.parse(req.getEndTime()))
                .available(req.getAvailable())
                .build();
        return toDTO(availabilityRepository.save(slot));
    }

    @Transactional
    public AvailabilityDTO updateSlot(Long slotId, AvailabilityRequest req) {
        Availability slot = availabilityRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found"));
        slot.setDayOfWeek(DayOfWeek.valueOf(req.getDayOfWeek().toUpperCase()));
        slot.setStartTime(LocalTime.parse(req.getStartTime()));
        slot.setEndTime(LocalTime.parse(req.getEndTime()));
        slot.setAvailable(req.getAvailable());
        return toDTO(availabilityRepository.save(slot));
    }

    @Transactional
    public void deleteSlot(Long slotId) { availabilityRepository.deleteById(slotId); }

    private AvailabilityDTO toDTO(Availability a) {
        return AvailabilityDTO.builder()
                .id(a.getId()).doctorId(a.getDoctor().getId())
                .doctorName(a.getDoctor().getUser().getName())
                .dayOfWeek(a.getDayOfWeek().name())
                .startTime(a.getStartTime().toString())
                .endTime(a.getEndTime().toString()).available(a.isAvailable()).build();
    }
}
