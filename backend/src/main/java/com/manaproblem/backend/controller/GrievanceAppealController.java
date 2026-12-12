
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.service.GrievanceAppealService;
import com.manaproblem.backend.vo.GrievanceAppealVO;

@RestController
@RequestMapping("/api/appeals")
public class GrievanceAppealController {

    private final GrievanceAppealService appealService;

    public GrievanceAppealController(
            GrievanceAppealService appealService) {
        this.appealService = appealService;
    }

    @PostMapping("/{grievanceId}")
    public GrievanceAppealVO submitAppeal(
            @PathVariable Integer grievanceId,
            @RequestBody AppealRequest request,
            Principal principal) {

        return appealService.submitAppeal(
                grievanceId, request.getReason(), getEmail(principal));
    }

    @PutMapping("/{appealId}/review")
    public GrievanceAppealVO reviewAppeal(
            @PathVariable Long appealId,
            @RequestBody ReviewRequest request,
            Principal principal) {

        return appealService.reviewAppeal(
                appealId,
                request.getDecision(),
                request.getRemarks(),
                getEmail(principal));
    }

    @GetMapping("/my")
    public List<GrievanceAppealVO> getMyAppeals(Principal principal) {
        return appealService.getMyAppeals(getEmail(principal));
    }

    @GetMapping("/admin/all")
    public List<GrievanceAppealVO> getAllAppeals(Principal principal) {
        return appealService.getAllAppeals(getEmail(principal));
    }

    @GetMapping("/admin/pending")
    public List<GrievanceAppealVO> getPendingAppeals(Principal principal) {
        return appealService.getPendingAppeals(getEmail(principal));
    }

    private String getEmail(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }
        return principal.getName();
    }

    public static class AppealRequest {
        private String reason;

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class ReviewRequest {
        private String decision;
        private String remarks;

        public String getDecision() { return decision; }
        public void setDecision(String decision) { this.decision = decision; }

        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }
}
