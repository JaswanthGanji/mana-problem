
package com.manaproblem.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GovernmentOfficeService;
import com.manaproblem.backend.vo.GovernmentOfficeVO;

@RestController
@RequestMapping("/api/government-offices")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class GovernmentOfficeController {

    private final GovernmentOfficeService officeService;

    public GovernmentOfficeController(GovernmentOfficeService officeService) {
        this.officeService = officeService;
    }

    @PostMapping
    public ResponseEntity<GovernmentOfficeVO> createOffice(
            @RequestBody GovernmentOfficeVO vo) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(officeService.createOffice(vo));
    }

    @GetMapping
    public ResponseEntity<List<GovernmentOfficeVO>> getAll() {
        return ResponseEntity.ok(officeService.getAllOffices());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GovernmentOfficeVO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(officeService.getOfficeById(id));
    }

    @GetMapping("/district/{districtId}")
    public ResponseEntity<List<GovernmentOfficeVO>> getByDistrict(
            @PathVariable Long districtId) {
        return ResponseEntity.ok(officeService.getByDistrict(districtId));
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<List<GovernmentOfficeVO>> getByLevel(
            @PathVariable String level) {
        return ResponseEntity.ok(officeService.getByLevel(level));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<GovernmentOfficeVO> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(officeService.updateStatus(id, status));
    }
}
