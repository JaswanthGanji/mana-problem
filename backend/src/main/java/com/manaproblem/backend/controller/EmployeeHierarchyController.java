
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.EmployeeHierarchyService;
import com.manaproblem.backend.vo.EmployeeHierarchyVO;

@RestController
@RequestMapping("/api/employee-hierarchy")
public class EmployeeHierarchyController {

    private final EmployeeHierarchyService hierarchyService;

    public EmployeeHierarchyController(
            EmployeeHierarchyService hierarchyService) {
        this.hierarchyService = hierarchyService;
    }

    // Super Admin assigns or changes reporting manager.
    // Pass managerUserId=null to remove the reporting manager.
    @PatchMapping("/{employeeUserId}/manager")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<EmployeeHierarchyVO> assignManager(
            @PathVariable Long employeeUserId,
            @RequestParam(required = false) Long managerUserId) {

        return ResponseEntity.ok(
            hierarchyService.assignManager(
                employeeUserId, managerUserId
            )
        );
    }

    // Employee views their reporting manager.
    @GetMapping("/my")
    @PreAuthorize(
        "hasAnyRole('FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD'," +
        "'DISTRICT_LEVEL_AUTHORITY','STATE_LEVEL_AUTHORITY')"
    )
    public ResponseEntity<EmployeeHierarchyVO> getMyHierarchy(
            Principal principal) {

        return ResponseEntity.ok(
            hierarchyService.getMyHierarchy(principal.getName())
        );
    }

    // Manager views employees reporting directly to them.
    @GetMapping("/my-team")
    @PreAuthorize(
        "hasAnyRole('FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD'," +
        "'DISTRICT_LEVEL_AUTHORITY','STATE_LEVEL_AUTHORITY','SUPER_ADMIN')"
    )
    public ResponseEntity<List<EmployeeHierarchyVO>> getMyTeam(
            Principal principal) {

        return ResponseEntity.ok(
            hierarchyService.getMyTeam(principal.getName())
        );
    }

    // Super Admin views an employee's complete direct hierarchy.
    @GetMapping("/employee/{employeeUserId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<EmployeeHierarchyVO> getEmployeeHierarchy(
            @PathVariable Long employeeUserId) {

        return ResponseEntity.ok(
            hierarchyService.getEmployeeHierarchy(employeeUserId)
        );
    }
}
