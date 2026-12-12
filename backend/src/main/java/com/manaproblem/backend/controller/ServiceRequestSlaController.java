
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.ServiceRequestSlaService;
import com.manaproblem.backend.vo.ServiceRequestSlaVO;

@RestController
@RequestMapping("/api/service-request-sla")
@CrossOrigin(origins = "http://localhost:5173")
public class ServiceRequestSlaController {

    private final ServiceRequestSlaService slaService;

    public ServiceRequestSlaController(
            ServiceRequestSlaService slaService) {
        this.slaService = slaService;
    }

    @PostMapping("/admin/{requestId}")
    public ResponseEntity<ServiceRequestSlaVO> createSla(
            @PathVariable Long requestId,
            Principal principal) {

        return ResponseEntity.ok(
                slaService.createSla(requestId, principal.getName()));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<ServiceRequestSlaVO>> getAllSla(
            Principal principal) {

        return ResponseEntity.ok(
                slaService.getAllSla(principal.getName()));
    }
}
