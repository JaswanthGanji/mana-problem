
package com.manaproblem.backend.controller;

import com.manaproblem.backend.service.DepartmentAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/departments/assignments")
public class DepartmentAssignmentController {

    private final DepartmentAssignmentService assignmentService;

    public DepartmentAssignmentController(
            DepartmentAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PutMapping("/{departmentId}/admin/{adminId}")
    public ResponseEntity<?> assignAdmin(
            @PathVariable Long departmentId,
            @PathVariable Long adminId) {

        try {
            return ResponseEntity.ok(
                    assignmentService.assignAdmin(adminId, departmentId)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/admin/{adminId}")
    public ResponseEntity<?> removeAssignment(
            @PathVariable Long adminId) {

        try {
            return ResponseEntity.ok(
                    assignmentService.removeAdminAssignment(adminId)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
