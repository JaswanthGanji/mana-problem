
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.DepartmentBO;
import com.manaproblem.backend.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<DepartmentBO> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public DepartmentBO createDepartment(DepartmentBO department) {

        if (department.getDepartmentName() == null ||
                department.getDepartmentName().trim().isEmpty()) {
            throw new IllegalArgumentException("Department name is required.");
        }

        String name = department.getDepartmentName().trim();

        if (departmentRepository.existsByDepartmentNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Department already exists.");
        }

        department.setId(null);
        department.setDepartmentName(name);
        department.setActive(true);

        return departmentRepository.save(department);
    }

    public DepartmentBO updateDepartment(Long id, DepartmentBO updatedDepartment) {

        DepartmentBO existing = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found."));

        if (updatedDepartment.getDepartmentName() == null ||
                updatedDepartment.getDepartmentName().trim().isEmpty()) {
            throw new IllegalArgumentException("Department name is required.");
        }

        String name = updatedDepartment.getDepartmentName().trim();

        boolean duplicate = departmentRepository
                .existsByDepartmentNameIgnoreCase(name);

        if (duplicate && !existing.getDepartmentName().equalsIgnoreCase(name)) {
            throw new IllegalArgumentException("Department name already exists.");
        }

        existing.setDepartmentName(name);
        existing.setDescription(updatedDepartment.getDescription());
        existing.setActive(updatedDepartment.isActive());

        return departmentRepository.save(existing);
    }

    public void deleteDepartment(Long id) {

        DepartmentBO department = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found."));

        departmentRepository.delete(department);
    }


    public List<DepartmentBO> getActiveDepartments() {
        return departmentRepository.findByActiveTrueOrderByDepartmentNameAsc();
    }

}
