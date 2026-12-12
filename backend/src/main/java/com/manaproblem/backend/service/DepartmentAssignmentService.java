
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.DepartmentBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.DepartmentRepository;
import com.manaproblem.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DepartmentAssignmentService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public DepartmentAssignmentService(
            UserRepository userRepository,
            DepartmentRepository departmentRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public Map<String, Object> assignAdmin(Long adminId, Long departmentId) {

        UserBO admin = userRepository.findByIdAndRole(adminId, "ADMIN")
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin account not found."));

        DepartmentBO department = departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Department not found."));

        if (!department.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot assign an inactive department.");
        }

        List<UserBO> admins = userRepository.findByRole("ADMIN");

        boolean departmentAlreadyAssigned = admins.stream()
                .anyMatch(existing ->
                        departmentId.equals(existing.getDepartmentId())
                                && !adminId.equals(existing.getId()));

        if (departmentAlreadyAssigned) {
            throw new IllegalArgumentException(
                    "This department already has an assigned Admin.");
        }

        admin.setDepartmentId(departmentId);
        userRepository.save(admin);

        Map<String, Object> result = new HashMap<>();
        result.put("adminId", admin.getId());
        result.put("adminName", admin.getFullName());
        result.put("adminEmail", admin.getEmail());
        result.put("departmentId", department.getId());
        result.put("departmentName", department.getDepartmentName());

        return result;
    }

    @Transactional
    public Map<String, Object> removeAdminAssignment(Long adminId) {

        UserBO admin = userRepository.findByIdAndRole(adminId, "ADMIN")
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin account not found."));

        admin.setDepartmentId(null);
        userRepository.save(admin);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Admin department assignment removed.");
        result.put("adminId", admin.getId());
        result.put("adminName", admin.getFullName());

        return result;
    }
}
