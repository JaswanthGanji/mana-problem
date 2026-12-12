
package com.manaproblem.backend.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.repository.DashboardRepository;
import com.manaproblem.backend.repository.DepartmentRepository;
import com.manaproblem.backend.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final DashboardRepository dashboardRepository;

private final UserRepository userRepository;
private final DepartmentRepository departmentRepository;

public DashboardService(
        DashboardRepository dashboardRepository,
        UserRepository userRepository,
        DepartmentRepository departmentRepository) {

    this.dashboardRepository = dashboardRepository;
    this.userRepository = userRepository;
    this.departmentRepository = departmentRepository;
}


    public Map<String, Object> getDashboardSummary() {

        Map<String, Object> result = new LinkedHashMap<>();

        Long total = dashboardRepository.countTotalGrievances();

        Map<String, Long> statusCounts =
                convertToMap(dashboardRepository.getStatusWiseCounts());

        result.put("totalGrievances", total);
        result.put("submitted", getCount(statusCounts, "Submitted"));
        result.put("inProgress", getCount(statusCounts, "In Progress"));
        result.put("resolved", getCount(statusCounts, "Resolved"));
        result.put("rejected", getCount(statusCounts, "Rejected"));
        result.put("statusWiseCounts", statusCounts);

        return result;
    }


    public Map<String, Object> getSuperAdminDashboardStats() {

    Map<String, Object> result = new LinkedHashMap<>();

    result.put("totalCitizens", userRepository.countByRole("CITIZEN"));
    result.put("totalAdmins", userRepository.countByRole("ADMIN"));
    result.put("totalGrievances", dashboardRepository.countTotalGrievances());
    result.put("totalDepartments", departmentRepository.count());

    return result;
}

    public Map<String, Long> getCategoryWiseReports() {
        return convertToMap(dashboardRepository.getCategoryWiseCounts());
    }

    public Map<String, Long> getPriorityWiseReports() {
        return convertToMap(dashboardRepository.getPriorityWiseCounts());
    }

    public Map<String, Long> getDistrictWiseReports() {
        return convertToMap(dashboardRepository.getDistrictWiseCounts());
    }

    private Map<String, Long> convertToMap(List<Object[]> rows) {

        Map<String, Long> result = new LinkedHashMap<>();

        for (Object[] row : rows) {
            String key = row[0] == null ? "Not Specified" : row[0].toString();
            Long count = ((Number) row[1]).longValue();

            result.put(key, count);
        }

        return result;
    }

    private Long getCount(Map<String, Long> counts, String status) {
        return counts.getOrDefault(status, 0L);
    }
}
