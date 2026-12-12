
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GrievanceStatusService;
import com.manaproblem.backend.vo.GrievanceStatusVO;

@RestController
@RequestMapping("/api/grievance-status")
public class GrievanceStatusController {

    private final GrievanceStatusService statusService;

    public GrievanceStatusController(
            GrievanceStatusService statusService) {
        this.statusService = statusService;
    }

    @PatchMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITIZEN','FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD','DISTRICT_LEVEL_AUTHORITY','STATE_LEVEL_AUTHORITY')")
    public ResponseEntity<GrievanceStatusVO> updateStatus(
            @RequestBody GrievanceStatusVO vo,
            Principal principal) {

        return ResponseEntity.ok(
            statusService.updateStatus(
                vo,
                principal.getName()
            )
        );
    }

    @GetMapping("/history/{grievanceId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<GrievanceStatusVO>> getHistory(
            @PathVariable Integer grievanceId) {

        return ResponseEntity.ok(
            statusService.getHistory(grievanceId)
        );
    }
}
