
package com.manaproblem.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GovernmentOfficeDepartmentService;
import com.manaproblem.backend.vo.GovernmentOfficeDepartmentVO;

@RestController
@RequestMapping("/api/government-office-departments")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class GovernmentOfficeDepartmentController {

    private final GovernmentOfficeDepartmentService mappingService;

    public GovernmentOfficeDepartmentController(
            GovernmentOfficeDepartmentService mappingService) {
        this.mappingService = mappingService;
    }

    @PostMapping
    public ResponseEntity<GovernmentOfficeDepartmentVO> assignDepartment(
            @RequestBody GovernmentOfficeDepartmentVO vo) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mappingService.assignDepartment(vo));
    }

    @GetMapping("/office/{officeId}")
    public ResponseEntity<List<GovernmentOfficeDepartmentVO>> getByOffice(
            @PathVariable Long officeId) {
        return ResponseEntity.ok(mappingService.getByOffice(officeId));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<GovernmentOfficeDepartmentVO>> getByDepartment(
            @PathVariable Long departmentId) {
        return ResponseEntity.ok(mappingService.getByDepartment(departmentId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<GovernmentOfficeDepartmentVO> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(mappingService.updateStatus(id, status));
    }
}
