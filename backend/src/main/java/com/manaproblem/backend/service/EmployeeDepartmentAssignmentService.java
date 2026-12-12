
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.EmployeeDepartmentAssignmentBO;
import com.manaproblem.backend.repository.EmployeeDepartmentAssignmentRepository;
import com.manaproblem.backend.repository.EmployeeProfileRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.repository.DepartmentRepository;
import com.manaproblem.backend.vo.EmployeeDepartmentAssignmentVO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class EmployeeDepartmentAssignmentService {

    private final EmployeeDepartmentAssignmentRepository assignmentRepository;
    private final EmployeeProfileRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeDepartmentAssignmentService(
            EmployeeDepartmentAssignmentRepository assignmentRepository,
            EmployeeProfileRepository employeeRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository) {
        this.assignmentRepository = assignmentRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public EmployeeDepartmentAssignmentBO assign(EmployeeDepartmentAssignmentVO vo) {

        if (vo.getEmployeeProfileId() == null ||
            vo.getDepartmentId() == null ||
            vo.getAssignedByUserId() == null) {
            throw new RuntimeException("Employee, department and assigning user are required");
        }

        var employee = employeeRepository.findById(vo.getEmployeeProfileId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (!"ACTIVE".equalsIgnoreCase(employee.getEmploymentStatus())) {
            throw new RuntimeException("Employee is not active");
        }

        if (!userRepository.existsById(vo.getAssignedByUserId())) {
            throw new RuntimeException("Assigning user not found");
        }

        if (!departmentRepository.existsById(vo.getDepartmentId())) {
            throw new RuntimeException("Department not found");
        }

        String type = vo.getAssignmentType() == null
                ? "PRIMARY"
                : vo.getAssignmentType().trim().toUpperCase(Locale.ROOT);

        if (!type.equals("PRIMARY") && !type.equals("ADDITIONAL")) {
            throw new RuntimeException("Assignment type must be PRIMARY or ADDITIONAL");
        }

        if (assignmentRepository
                .existsByEmployeeProfileIdAndDepartmentIdAndAssignmentStatus(
                        vo.getEmployeeProfileId(), vo.getDepartmentId(), "ACTIVE")) {
            throw new RuntimeException("Active assignment already exists");
        }

        List<EmployeeDepartmentAssignmentBO> currentAssignments =
                assignmentRepository.findByEmployeeProfileIdAndAssignmentStatus(
                        vo.getEmployeeProfileId(), "ACTIVE");

        if (type.equals("PRIMARY") &&
            currentAssignments.stream().anyMatch(
                a -> "PRIMARY".equalsIgnoreCase(a.getAssignmentType()))) {
            throw new RuntimeException("Employee already has an active primary department");
        }

        EmployeeDepartmentAssignmentBO assignment =
                new EmployeeDepartmentAssignmentBO();

        assignment.setEmployeeProfileId(vo.getEmployeeProfileId());
        assignment.setDepartmentId(vo.getDepartmentId());
        assignment.setAssignmentType(type);
        assignment.setAssignmentStatus("ACTIVE");
        assignment.setEffectiveFrom(
                vo.getEffectiveFrom() == null ? LocalDate.now() : vo.getEffectiveFrom());
        assignment.setEffectiveTo(null);
        assignment.setAssignedByUserId(vo.getAssignedByUserId());

        return assignmentRepository.save(assignment);
    }

    public List<EmployeeDepartmentAssignmentBO> getAll() {
        return assignmentRepository.findAll();
    }

    public List<EmployeeDepartmentAssignmentBO> getByEmployee(Long employeeId) {
        return assignmentRepository.findByEmployeeProfileId(employeeId);
    }

    public List<EmployeeDepartmentAssignmentBO> getByDepartment(Long departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new RuntimeException("Department not found");
        }
        return assignmentRepository.findByDepartmentId(departmentId);
    }

    @Transactional
    public EmployeeDepartmentAssignmentBO deactivate(Long id) {
        EmployeeDepartmentAssignmentBO assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!"ACTIVE".equalsIgnoreCase(assignment.getAssignmentStatus())) {
            throw new RuntimeException("Assignment is already inactive");
        }

        assignment.setAssignmentStatus("INACTIVE");
        assignment.setEffectiveTo(LocalDate.now());

        return assignmentRepository.save(assignment);
    }
}
