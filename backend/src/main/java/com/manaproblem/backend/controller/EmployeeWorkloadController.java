
package com.manaproblem.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.EmployeeWorkloadService;
import com.manaproblem.backend.vo.EmployeeWorkloadVO;

@RestController
@RequestMapping("/api/employee-workload")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class EmployeeWorkloadController {

    private final EmployeeWorkloadService workloadService;

    public EmployeeWorkloadController(
            EmployeeWorkloadService workloadService) {
        this.workloadService = workloadService;
    }

    // Get workload of all employees

    @GetMapping
    public ResponseEntity<List<EmployeeWorkloadVO>> getAllWorkloads() {

        return ResponseEntity.ok(
                workloadService.getAllEmployeeWorkloads()
        );
    }

    // Get workload of a specific employee

    @GetMapping("/{employeeProfileId}")
    public ResponseEntity<EmployeeWorkloadVO> getEmployeeWorkload(
            @PathVariable Long employeeProfileId) {

        return ResponseEntity.ok(
                workloadService.getEmployeeWorkload(employeeProfileId)
        );
    }
}
