
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.EmployeeAvailabilityService;
import com.manaproblem.backend.vo.EmployeeAvailabilityVO;

@RestController
@RequestMapping("/api/employee-availability")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class EmployeeAvailabilityController {

    private final EmployeeAvailabilityService availabilityService;

    public EmployeeAvailabilityController(
            EmployeeAvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PostMapping
    public ResponseEntity<EmployeeAvailabilityVO> updateAvailability(
            @RequestBody EmployeeAvailabilityVO vo,
            Principal principal) {

        EmployeeAvailabilityVO response =
                availabilityService.updateAvailability(
                    vo, principal.getName()
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<EmployeeAvailabilityVO>> getAll() {

        return ResponseEntity.ok(
            availabilityService.getAllAvailability()
        );
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<EmployeeAvailabilityVO>>
            getEmployeeHistory(@PathVariable Long employeeId) {

        return ResponseEntity.ok(
            availabilityService.getEmployeeHistory(employeeId)
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<EmployeeAvailabilityVO>>
            getByStatus(@PathVariable String status) {

        return ResponseEntity.ok(
            availabilityService.getByStatus(status)
        );
    }
}
