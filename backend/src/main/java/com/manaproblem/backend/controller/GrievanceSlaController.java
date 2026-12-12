
package com.manaproblem.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GrievanceSlaService;
import com.manaproblem.backend.vo.GrievanceSlaVO;

@RestController
@RequestMapping("/api/grievance-sla")
public class GrievanceSlaController {

    private final GrievanceSlaService slaService;

    public GrievanceSlaController(GrievanceSlaService slaService) {
        this.slaService = slaService;
    }

    
@PostMapping("/{grievanceId}")
public GrievanceSlaVO createSla(@PathVariable Integer grievanceId) {
    return slaService.createSla(grievanceId);
}


    @GetMapping("/{grievanceId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GrievanceSlaVO> getSla(
            @PathVariable Integer grievanceId) {

        return ResponseEntity.ok(
                slaService.getSlaByGrievance(grievanceId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<GrievanceSlaVO>> getAllSla() {

        return ResponseEntity.ok(slaService.getAllSla());
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<GrievanceSlaVO>> getOverdueSla() {

        return ResponseEntity.ok(slaService.getOverdueSla());
    }

    @PutMapping("/{grievanceId}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<GrievanceSlaVO> completeSla(
            @PathVariable Integer grievanceId) {

        return ResponseEntity.ok(
                slaService.completeSla(grievanceId));
    }
}
