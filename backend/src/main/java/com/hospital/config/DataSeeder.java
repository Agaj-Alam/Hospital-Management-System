package com.hospital.config;

import com.hospital.entity.*;
import com.hospital.enums.Role;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * DATA SEEDER — populates the database with initial data on startup.
 * Creates: admin user, departments, sample doctors, and availability slots.
 * Only runs if the database is empty (checks for existing users).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private AvailabilityRepository availabilityRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return; // Skip if data exists

        // Create departments
        Department cardiology = departmentRepository.save(
                Department.builder().name("Cardiology").description("Heart and cardiovascular system").build());
        Department neurology = departmentRepository.save(
                Department.builder().name("Neurology").description("Brain and nervous system").build());
        Department orthopedic = departmentRepository.save(
                Department.builder().name("Orthopedic").description("Bones, joints, and muscles").build());
        Department dermatology = departmentRepository.save(
                Department.builder().name("Dermatology").description("Skin, hair, and nails").build());
        Department pediatrics = departmentRepository.save(
                Department.builder().name("Pediatrics").description("Children's health and development").build());

        // Create admin user (admin@hospital.com / admin123)
        userRepository.save(User.builder()
                .name("System Admin").email("admin@hospital.com")
                .password(passwordEncoder.encode("admin123"))
                .phone("9999999999").role(Role.ROLE_ADMIN).build());

        // Create sample doctors
        createDoctor("Dr. Arun Sharma", "arun@hospital.com", "Cardiologist",
                "MBBS, MD Cardiology", 15, 500.0, cardiology);
        createDoctor("Dr. Priya Patel", "priya@hospital.com", "Neurologist",
                "MBBS, DM Neurology", 12, 600.0, neurology);
        createDoctor("Dr. Rajesh Kumar", "rajesh@hospital.com", "Orthopedic Surgeon",
                "MBBS, MS Orthopedics", 10, 450.0, orthopedic);
        createDoctor("Dr. Sneha Gupta", "sneha@hospital.com", "Dermatologist",
                "MBBS, MD Dermatology", 8, 400.0, dermatology);
        createDoctor("Dr. Vikram Singh", "vikram@hospital.com", "Pediatrician",
                "MBBS, MD Pediatrics", 20, 350.0, pediatrics);

        System.out.println("✅ Database seeded successfully!");
        System.out.println("   Admin: admin@hospital.com / admin123");
        System.out.println("   Doctors: arun/priya/rajesh/sneha/vikram@hospital.com / doctor123");
    }

    private void createDoctor(String name, String email, String specialization,
                               String qualification, int exp, double fee, Department dept) {
        User user = userRepository.save(User.builder()
                .name(name).email(email)
                .password(passwordEncoder.encode("doctor123"))
                .phone("9876543210").role(Role.ROLE_DOCTOR).build());

        Doctor doctor = doctorRepository.save(Doctor.builder()
                .user(user).specialization(specialization)
                .qualification(qualification).experienceYears(exp)
                .consultationFee(fee).department(dept)
                .bio("Experienced " + specialization + " with " + exp + " years of practice.").build());

        // Add availability slots (Mon-Fri, 9AM-5PM, 30-min slots)
        for (DayOfWeek day : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)) {
            for (int hour = 9; hour < 17; hour++) {
                availabilityRepository.save(Availability.builder()
                        .doctor(doctor).dayOfWeek(day)
                        .startTime(LocalTime.of(hour, 0)).endTime(LocalTime.of(hour, 30)).build());
                availabilityRepository.save(Availability.builder()
                        .doctor(doctor).dayOfWeek(day)
                        .startTime(LocalTime.of(hour, 30)).endTime(LocalTime.of(hour + 1, 0)).build());
            }
        }
    }
}
