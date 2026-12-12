
package com.manaproblem.backend.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.EmployeeService;
import com.manaproblem.backend.vo.EmployeeProfileVO;

@RestController
@RequestMapping("/api/employees")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // CREATE EMPLOYEE
    @PostMapping
    public EmployeeProfileVO createEmployee(
            @RequestBody EmployeeProfileVO vo) {

        return employeeService.createEmployee(vo);
    }

    // GET ALL EMPLOYEES
    @GetMapping
    public List<EmployeeProfileVO> getAllEmployees() {

        return employeeService.getAllEmployees();
    }

    // GET EMPLOYEE BY ID
    @GetMapping("/{id}")
    public EmployeeProfileVO getEmployeeById(
            @PathVariable Long id) {

        return employeeService.getEmployeeById(id);
    }

    // GET EMPLOYEES BY ROLE
    @GetMapping("/role/{role}")
    public List<EmployeeProfileVO> getEmployeesByRole(
            @PathVariable String role) {

        return employeeService.getEmployeesByRole(role);
    }

    // GET EMPLOYEES BY DISTRICT
    @GetMapping("/district/{districtId}")
    public List<EmployeeProfileVO> getEmployeesByDistrict(
            @PathVariable Long districtId) {

        return employeeService.getEmployeesByDistrict(districtId);
    }

    // UPDATE EMPLOYMENT STATUS
    @PatchMapping("/{id}/status")
    public EmployeeProfileVO updateEmploymentStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return employeeService.updateEmploymentStatus(id, status);
    }
}
