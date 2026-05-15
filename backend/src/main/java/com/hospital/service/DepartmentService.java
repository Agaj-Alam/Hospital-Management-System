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

/** Department Service — CRUD operations for hospital departments. */
@Service
public class DepartmentService {

    @Autowired private DepartmentRepository departmentRepository;

    public List<DepartmentDTO> getAllDepartments() {
        return departmentRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public DepartmentDTO getDepartmentById(Long id) {
        return toDTO(departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found")));
    }

    @Transactional
    public DepartmentDTO createDepartment(DepartmentDTO dto) {
        if (departmentRepository.existsByName(dto.getName())) {
            throw new BadRequestException("Department already exists");
        }
        Department dept = Department.builder()
                .name(dto.getName()).description(dto.getDescription()).active(true).build();
        return toDTO(departmentRepository.save(dept));
    }

    @Transactional
    public DepartmentDTO updateDepartment(Long id, DepartmentDTO dto) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        dept.setName(dto.getName());
        dept.setDescription(dto.getDescription());
        dept.setActive(dto.isActive());
        return toDTO(departmentRepository.save(dept));
    }

    @Transactional
    public void deleteDepartment(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        dept.setActive(false);
        departmentRepository.save(dept);
    }

    private DepartmentDTO toDTO(Department d) {
        return DepartmentDTO.builder()
                .id(d.getId()).name(d.getName()).description(d.getDescription())
                .active(d.isActive())
                .doctorCount(d.getDoctors() != null ? d.getDoctors().size() : 0)
                .build();
    }
}
