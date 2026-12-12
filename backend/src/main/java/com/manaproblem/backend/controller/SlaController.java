
package com.manaproblem.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.SlaService;
import com.manaproblem.backend.vo.SlaVO;

@RestController
@RequestMapping("/api/sla")
public class SlaController {

    private final SlaService slaService;

    public SlaController(SlaService slaService) {
        this.slaService = slaService;
    }

    @PostMapping("/configure")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<String> saveSla(@RequestBody SlaVO vo) {
        return ResponseEntity.ok(slaService.saveSla(vo));
    }

    @GetMapping("/configurations")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllSla() {
        return ResponseEntity.ok(slaService.getAllSla());
    }

    @PostMapping("/start/{grievanceId}/{departmentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD')")
    public ResponseEntity<String> startTracking(
            @PathVariable Integer grievanceId,
            @PathVariable Long departmentId) {

        return ResponseEntity.ok(
            slaService.startTracking(grievanceId, departmentId)
        );
    }

    @PostMapping("/complete/{grievanceId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FIELD_OFFICER','SUPERVISOR','DEPARTMENT_HEAD')")
    public ResponseEntity<String> completeTracking(
            @PathVariable Integer grievanceId) {

        return ResponseEntity.ok(
            slaService.completeTracking(grievanceId)
        );
    }

    @GetMapping("/tracking/{grievanceId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> getTracking(
            @PathVariable Integer grievanceId) {

        return ResponseEntity.ok(
            slaService.getTracking(grievanceId)
        );
    }
}
