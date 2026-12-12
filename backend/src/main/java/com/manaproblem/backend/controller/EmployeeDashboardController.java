
package com.manaproblem.backend.controller;

import com.manaproblem.backend.service.EmployeeDashboardService;
import com.manaproblem.backend.vo.EmployeeDashboardVO;
import com.manaproblem.backend.vo.EmployeeTaskVO;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/employee")
@CrossOrigin(origins = "http://localhost:5173")
public class EmployeeDashboardController {

    private final EmployeeDashboardService dashboardService;

    public EmployeeDashboardController(
            EmployeeDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public EmployeeDashboardVO getDashboard(Principal principal) {
        return dashboardService.getDashboard(principal.getName());
    }

    @GetMapping("/my-tasks")
    public List<EmployeeTaskVO> getMyTasks(Principal principal) {
        return dashboardService.getMyTasks(principal.getName());
    }
}
