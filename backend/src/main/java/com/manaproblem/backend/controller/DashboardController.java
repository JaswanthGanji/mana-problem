
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.service.DashboardService;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    public DashboardController(
            DashboardService dashboardService,
            UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary(Principal principal) {
        validateAdmin(principal);
        return dashboardService.getDashboardSummary();
    }

    @GetMapping("/category")
    public Map<String, Long> getCategoryReports(Principal principal) {
        validateAdmin(principal);
        return dashboardService.getCategoryWiseReports();
    }

    @GetMapping("/priority")
    public Map<String, Long> getPriorityReports(Principal principal) {
        validateAdmin(principal);
        return dashboardService.getPriorityWiseReports();
    }

    @GetMapping("/district")
    public Map<String, Long> getDistrictReports(Principal principal) {
        validateAdmin(principal);
        return dashboardService.getDistrictWiseReports();
    }

    private void validateAdmin(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }

        UserBO user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }
    }
}
