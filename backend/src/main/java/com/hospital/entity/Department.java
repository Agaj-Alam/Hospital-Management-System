package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * ============================================================
 * DEPARTMENT ENTITY
 * ============================================================
 * 
 * Represents hospital departments (Cardiology, Neurology, etc.).
 * Doctors are organized under departments.
 * 
 * Relationships:
 * - @OneToMany -> Doctor (a department has many doctors)
 */
@Entity
@Table(name = "departments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Department name (e.g., "Cardiology") — must be unique */
    @Column(nullable = false, unique = true)
    private String name;

    /** Brief description of the department */
    @Column(length = 500)
    private String description;

    /** Whether the department is currently active */
    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    /**
     * One-to-many: one department has many doctors.
     * mappedBy = "department" refers to the field name in Doctor entity.
     * CascadeType.ALL = operations on department cascade to doctors.
     * 
     * @ToString.Exclude prevents infinite loop in Lombok's toString
     * (Doctor -> Department -> [Doctor list] -> Department -> ...)
     */
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Doctor> doctors;
}
