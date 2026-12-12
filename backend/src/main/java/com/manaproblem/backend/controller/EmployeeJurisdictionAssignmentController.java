
package com.manaproblem.backend.controller;

import com.manaproblem.backend.bo.EmployeeJurisdictionAssignmentBO;
import com.manaproblem.backend.service.EmployeeJurisdictionAssignmentService;
import com.manaproblem.backend.vo.EmployeeJurisdictionAssignmentVO;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/employee-jurisdictions")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class EmployeeJurisdictionAssignmentController {

    private final EmployeeJurisdictionAssignmentService service;

    public EmployeeJurisdictionAssignmentController(
            EmployeeJurisdictionAssignmentService service) {
        this.service = service;
    }

    @PostMapping
    public EmployeeJurisdictionAssignmentBO assign(
            @RequestBody EmployeeJurisdictionAssignmentVO vo,
            Principal principal) {
        return service.assign(vo, principal.getName());
    }

    @GetMapping
    public List<EmployeeJurisdictionAssignmentBO> getAll() {
        return service.getAll();
    }

    @GetMapping("/employee/{employeeId}")
    public List<EmployeeJurisdictionAssignmentBO> getByEmployee(
            @PathVariable Long employeeId) {
        return service.getByEmployee(employeeId);
    }

    @GetMapping("/district/{districtId}")
    public List<EmployeeJurisdictionAssignmentBO> getByDistrict(
            @PathVariable Long districtId) {
        return service.getByDistrict(districtId);
    }

    @PatchMapping("/{id}/deactivate")
    public EmployeeJurisdictionAssignmentBO deactivate(
            @PathVariable Long id) {
        return service.deactivate(id);
    }
}
