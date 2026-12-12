
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.ServiceRequestService;
import com.manaproblem.backend.vo.ServiceRequestVO;

@RestController
@RequestMapping("/api/service-requests")
@CrossOrigin(origins = "http://localhost:5173")
public class ServiceRequestController {

    private final ServiceRequestService requestService;

    public ServiceRequestController(ServiceRequestService requestService) {
        this.requestService = requestService;
    }

    // Citizen: Create a service request
    @PostMapping
    public ResponseEntity<ServiceRequestVO> createRequest(
            @RequestBody ServiceRequestVO vo,
            Principal principal) {

        return ResponseEntity.ok(
                requestService.createRequest(vo, principal.getName()));
    }

    // Citizen: View own requests
    @GetMapping("/my")
    public ResponseEntity<List<ServiceRequestVO>> getMyRequests(
            Principal principal) {

        return ResponseEntity.ok(
                requestService.getMyRequests(principal.getName()));
    }

    // Citizen: View one own request
    @GetMapping("/my/{id}")
    public ResponseEntity<ServiceRequestVO> getMyRequest(
            @PathVariable Long id,
            Principal principal) {

        return ResponseEntity.ok(
                requestService.getMyRequest(id, principal.getName()));
    }

    // Admin: View all requests
    @GetMapping("/admin/all")
    public ResponseEntity<List<ServiceRequestVO>> getAllRequests() {

        return ResponseEntity.ok(requestService.getAllRequests());
    }

    // Admin: Filter requests by status
    @GetMapping("/admin/status/{status}")
    public ResponseEntity<List<ServiceRequestVO>> getRequestsByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                requestService.getRequestsByStatus(status));
    }

    
@PutMapping("/admin/{id}/status")
public ResponseEntity<ServiceRequestVO> updateStatus(
        @PathVariable Long id,
        @RequestBody Map<String, String> request,
        Principal principal) {

    return ResponseEntity.ok(
            requestService.updateStatus(
                    id,
                    request.get("status"),
                    principal.getName()
            )
    );
}

}
