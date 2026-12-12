
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.ServiceRequestAssignmentService;
import com.manaproblem.backend.vo.ServiceRequestAssignmentVO;

@RestController
@RequestMapping("/api/service-request-assignments")
@CrossOrigin(origins = "http://localhost:5173")
public class ServiceRequestAssignmentController {

    private final ServiceRequestAssignmentService assignmentService;

    public ServiceRequestAssignmentController(
            ServiceRequestAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    // Admin: Assign request to employee
    @PostMapping("/admin/assign")
    public ResponseEntity<ServiceRequestAssignmentVO> assignRequest(
            @RequestBody Map<String, Object> body,
            Principal principal) {

        Long requestId = Long.valueOf(body.get("requestId").toString());
        Long employeeId = Long.valueOf(body.get("employeeId").toString());

        String remarks = body.get("remarks") == null
                ? null : body.get("remarks").toString();

        return ResponseEntity.ok(
                assignmentService.assignRequest(
                        requestId,
                        employeeId,
                        remarks,
                        principal.getName()
                )
        );
    }

    // Employee: View own assignments
    @GetMapping("/employee/my")
    public ResponseEntity<List<ServiceRequestAssignmentVO>> getMyAssignments(
            Principal principal) {

        return ResponseEntity.ok(
                assignmentService.getMyAssignments(principal.getName()));
    }

    // Admin: View all assignments
    @GetMapping("/admin/all")
    public ResponseEntity<List<ServiceRequestAssignmentVO>> getAllAssignments(
            Principal principal) {

        return ResponseEntity.ok(
                assignmentService.getAllAssignments(principal.getName()));
    }

    // Employee: Update assignment progress
    @PutMapping("/employee/{assignmentId}/status")
    public ResponseEntity<ServiceRequestAssignmentVO> updateStatus(
            @PathVariable Long assignmentId,
            @RequestBody Map<String, String> body,
            Principal principal) {

        return ResponseEntity.ok(
                assignmentService.updateAssignmentStatus(
                        assignmentId,
                        body.get("status"),
                        body.get("remarks"),
                        principal.getName()
                )
        );
    }
}
