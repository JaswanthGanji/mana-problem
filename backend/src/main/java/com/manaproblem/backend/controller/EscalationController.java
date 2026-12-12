
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.EscalationService;
import com.manaproblem.backend.vo.EscalationVO;

@RestController
@RequestMapping("/api/escalations")
public class EscalationController {

    private final EscalationService escalationService;

    public EscalationController(EscalationService escalationService) {
        this.escalationService = escalationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPERVISOR','DEPARTMENT_HEAD','DISTRICT_LEVEL_AUTHORITY','STATE_LEVEL_AUTHORITY')")
    public ResponseEntity<String> createEscalation(
            @RequestBody EscalationVO vo,
            Principal principal) {

        return ResponseEntity.ok(
            escalationService.createEscalation(vo, principal.getName())
        );
    }

    @PatchMapping("/{escalationId}/resolve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD','DISTRICT_LEVEL_AUTHORITY','STATE_LEVEL_AUTHORITY')")
    public ResponseEntity<String> resolveEscalation(
            @PathVariable Long escalationId,
            @RequestBody(required = false) Map<String, String> request,
            Principal principal) {

        String remarks = request == null ? null : request.get("remarks");

        return ResponseEntity.ok(
            escalationService.resolveEscalation(
                escalationId, remarks, principal.getName()
            )
        );
    }

    @GetMapping("/grievance/{grievanceId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getGrievanceEscalations(
            @PathVariable Integer grievanceId) {

        return ResponseEntity.ok(
            escalationService.getGrievanceEscalations(grievanceId)
        );
    }

    @GetMapping("/pending/{employeeProfileId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getPendingEscalations(
            @PathVariable Long employeeProfileId) {

        return ResponseEntity.ok(
            escalationService.getPendingEscalations(employeeProfileId)
        );
    }
}
