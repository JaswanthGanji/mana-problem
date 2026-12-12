
package com.manaproblem.backend.controller;

import com.manaproblem.backend.service.ServiceRequestApprovalService;
import com.manaproblem.backend.vo.ServiceRequestApprovalVO;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-request-approvals")
@CrossOrigin(origins = "http://localhost:5173")
public class ServiceRequestApprovalController {

    private final ServiceRequestApprovalService approvalService;

    public ServiceRequestApprovalController(
            ServiceRequestApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    // EMPLOYEE: Submit recommendation
    @PostMapping("/employee/{requestId}/recommendation")
    public ServiceRequestApprovalVO employeeRecommendation(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> body,
            Principal principal) {

        return approvalService.employeeRecommendation(
                requestId,
                body.get("action"),
                body.get("remarks"),
                principal.getName());
    }

    // ADMIN: Final decision
    @PostMapping("/admin/{requestId}/decision")
    public ServiceRequestApprovalVO adminDecision(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> body,
            Principal principal) {

        return approvalService.adminDecision(
                requestId,
                body.get("action"),
                body.get("remarks"),
                principal.getName());
    }

    // ADMIN: View all approval history
    @GetMapping("/admin/all")
    public List<ServiceRequestApprovalVO> getAllHistory(
            Principal principal) {
        return approvalService.getAllHistory(principal.getName());
    }

    // ADMIN, CITIZEN owner or assigned EMPLOYEE: View history
    @GetMapping("/{requestId}/history")
    public List<ServiceRequestApprovalVO> getRequestHistory(
            @PathVariable Long requestId,
            Principal principal) {

        return approvalService.getRequestHistory(
                requestId, principal.getName());
    }
}
