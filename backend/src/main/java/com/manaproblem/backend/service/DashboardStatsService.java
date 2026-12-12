
package com.manaproblem.backend.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.repository.GrievanceRepository;

@Service
public class DashboardStatsService {

    private final UserRepository userRepository;
    private final GrievanceRepository grievanceRepository;

    public DashboardStatsService(
            UserRepository userRepository,
            GrievanceRepository grievanceRepository) {
        this.userRepository = userRepository;
        this.grievanceRepository = grievanceRepository;
    }

    public Map<String, Long> getDashboardStats() {

        Map<String, Long> stats = new HashMap<>();

        stats.put("totalCitizens",
                userRepository.countByRole("CITIZEN"));

        stats.put("totalAdmins",
                userRepository.countByRole("ADMIN"));

        stats.put("totalGrievances",
                grievanceRepository.count());

        stats.put("totalDepartments",
                grievanceRepository.countDistinctDepartments());

        return stats;
    }
}
