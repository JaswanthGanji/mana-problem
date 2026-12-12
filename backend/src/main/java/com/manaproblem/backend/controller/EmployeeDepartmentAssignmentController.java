
package com.manaproblem.backend.controller;

import com.manaproblem.backend.bo.EmployeeDepartmentAssignmentBO;
import com.manaproblem.backend.service.EmployeeDepartmentAssignmentService;
import com.manaproblem.backend.vo.EmployeeDepartmentAssignmentVO;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee-department-assignments")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class EmployeeDepartmentAssignmentController {

    private final EmployeeDepartmentAssignmentService service;

    public EmployeeDepartmentAssignmentController(
            EmployeeDepartmentAssignmentService service) {
        this.service = service;
    }

    @PostMapping
    public EmployeeDepartmentAssignmentBO assign(
            @RequestBody EmployeeDepartmentAssignmentVO vo) {
        return service.assign(vo);
    }

    @GetMapping
    public List<EmployeeDepartmentAssignmentBO> getAll() {
        return service.getAll();
    }

    @GetMapping("/employee/{employeeId}")
    public List<EmployeeDepartmentAssignmentBO> getByEmployee(
            @PathVariable Long employeeId) {
        return service.getByEmployee(employeeId);
    }

    @GetMapping("/department/{departmentId}")
    public List<EmployeeDepartmentAssignmentBO> getByDepartment(
            @PathVariable Long departmentId) {
        return service.getByDepartment(departmentId);
    }

    @PatchMapping("/{id}/deactivate")
    public EmployeeDepartmentAssignmentBO deactivate(@PathVariable Long id) {
        return service.deactivate(id);
    }
}
