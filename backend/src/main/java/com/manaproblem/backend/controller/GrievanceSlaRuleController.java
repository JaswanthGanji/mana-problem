
package com.manaproblem.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GrievanceSlaRuleService;
import com.manaproblem.backend.vo.GrievanceSlaRuleVO;

@RestController
@RequestMapping("/api/grievance-sla-rules")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class GrievanceSlaRuleController {

    private final GrievanceSlaRuleService service;

    public GrievanceSlaRuleController(GrievanceSlaRuleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<GrievanceSlaRuleVO> createRule(
            @RequestBody GrievanceSlaRuleVO vo) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createRule(vo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GrievanceSlaRuleVO> updateRule(
            @PathVariable Long id,
            @RequestBody GrievanceSlaRuleVO vo) {

        return ResponseEntity.ok(service.updateRule(id, vo));
    }

    @GetMapping
    public ResponseEntity<List<GrievanceSlaRuleVO>> getAllRules() {
        return ResponseEntity.ok(service.getAllRules());
    }

    @GetMapping("/active")
    public ResponseEntity<List<GrievanceSlaRuleVO>> getActiveRules() {
        return ResponseEntity.ok(service.getActiveRules());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateRule(@PathVariable Long id) {

        service.deactivateRule(id);
        return ResponseEntity.noContent().build();
    }
}
