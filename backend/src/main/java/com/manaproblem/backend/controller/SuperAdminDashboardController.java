package com.manaproblem.backend.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.manaproblem.backend.service.DashboardService;

@RestController
@RequestMapping("/api/super-admin/dashboard")
public class SuperAdminDashboardController {

    private final DashboardService dashboardService;

    public SuperAdminDashboardController(
            DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public Map<String, Object> getSuperAdminDashboardStats() {
        return dashboardService.getSuperAdminDashboardStats();
    }
}