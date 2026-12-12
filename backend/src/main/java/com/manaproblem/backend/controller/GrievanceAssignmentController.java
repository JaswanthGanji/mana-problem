
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GrievanceAssignmentService;
import com.manaproblem.backend.vo.GrievanceAssignmentVO;

@RestController
@RequestMapping("/api/grievance-assignments")
public class GrievanceAssignmentController {

    private final GrievanceAssignmentService assignmentService;

    public GrievanceAssignmentController(
            GrievanceAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<GrievanceAssignmentVO> assign(
            @RequestBody GrievanceAssignmentVO vo,
            Principal principal) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentService.assignGrievance(
                    vo, principal.getName()
                ));
    }

    @PostMapping("/{assignmentId}/transfer")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<GrievanceAssignmentVO> transfer(
            @PathVariable Long assignmentId,
            @RequestBody GrievanceAssignmentVO vo,
            Principal principal) {

        return ResponseEntity.ok(
            assignmentService.transferGrievance(
                assignmentId, vo, principal.getName()
            )
        );
    }

    @PostMapping("/{assignmentId}/accept")
    @PreAuthorize("hasAnyRole('FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD','DISTRICT_LEVEL_AUTHORITY','STATE_LEVEL_AUTHORITY')")
    public ResponseEntity<GrievanceAssignmentVO> accept(
            @PathVariable Long assignmentId,
            Principal principal) {

        return ResponseEntity.ok(
            assignmentService.acceptAssignment(
                assignmentId, principal.getName()
            )
        );
    }

    @GetMapping("/grievance/{grievanceId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<GrievanceAssignmentVO>> getGrievanceHistory(
            @PathVariable Integer grievanceId) {

        return ResponseEntity.ok(
            assignmentService.getGrievanceHistory(grievanceId)
        );
    }

    @GetMapping("/employee/{employeeProfileId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD','DISTRICT_LEVEL_AUTHORITY','STATE_LEVEL_AUTHORITY')")
    public ResponseEntity<List<GrievanceAssignmentVO>> getEmployeeAssignments(
            @PathVariable Long employeeProfileId) {

        return ResponseEntity.ok(
            assignmentService.getEmployeeAssignments(employeeProfileId)
        );
    }


@PostMapping("/auto-assign/{grievanceId}")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public ResponseEntity<GrievanceAssignmentVO> autoAssign(
        @PathVariable Integer grievanceId,
        Principal principal) {

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(assignmentService.autoAssignGrievance(
                    grievanceId,
                    principal.getName()
            ));
}

}
