
package com.manaproblem.backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.vo.SlaVO;

@Service
public class SlaService {

    private final JdbcTemplate jdbcTemplate;

    public SlaService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Create or update department SLA configuration
    public String saveSla(SlaVO vo) {

        if (vo.getDepartmentId() == null
                || vo.getPriority() == null
                || vo.getResolutionHours() == null
                || vo.getResolutionHours() <= 0) {
            throw new RuntimeException("Invalid SLA details");
        }

        String priority = vo.getPriority().trim().toUpperCase();

        if (!List.of("LOW", "MEDIUM", "HIGH", "URGENT")
                .contains(priority)) {
            throw new RuntimeException("Invalid priority");
        }

        Integer departmentCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM departments WHERE id = ?",
            Integer.class,
            vo.getDepartmentId()
        );

        if (departmentCount == null || departmentCount == 0) {
            throw new RuntimeException("Department not found");
        }

        jdbcTemplate.update(
            "INSERT INTO grievance_sla " +
            "(department_id, priority, resolution_hours, is_active) " +
            "VALUES (?, ?, ?, TRUE) " +
            "ON DUPLICATE KEY UPDATE " +
            "resolution_hours = VALUES(resolution_hours), " +
            "is_active = TRUE",
            vo.getDepartmentId(),
            priority,
            vo.getResolutionHours()
        );

        return "SLA configuration saved successfully";
    }

    public List<Map<String, Object>> getAllSla() {

        return jdbcTemplate.queryForList(
            "SELECT s.*, d.* " +
            "FROM grievance_sla s " +
            "JOIN departments d ON d.id = s.department_id " +
            "ORDER BY s.department_id, s.priority"
        );
    }

    // Start SLA tracking for a grievance
    @Transactional
    public String startTracking(Integer grievanceId, Long departmentId) {

        if (grievanceId == null || departmentId == null) {
            throw new RuntimeException(
                "Grievance ID and department ID are required"
            );
        }

        Map<String, Object> grievance = jdbcTemplate.queryForMap(
            "SELECT id, priority FROM grievances WHERE id = ? FOR UPDATE",
            grievanceId
        );

        String priority = String.valueOf(
            grievance.get("priority")
        ).trim().toUpperCase();

        Map<String, Object> sla = jdbcTemplate.queryForMap(
            "SELECT id, resolution_hours FROM grievance_sla " +
            "WHERE department_id = ? AND priority = ? AND is_active = TRUE",
            departmentId,
            priority
        );

        Long slaId = ((Number) sla.get("id")).longValue();
        Integer hours = ((Number) sla.get("resolution_hours")).intValue();

        Integer existing = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM grievance_sla_tracking " +
            "WHERE grievance_id = ?",
            Integer.class,
            grievanceId
        );

        if (existing != null && existing > 0) {
            throw new RuntimeException(
                "SLA tracking already exists for this grievance"
            );
        }

        jdbcTemplate.update(
            "INSERT INTO grievance_sla_tracking " +
            "(grievance_id, sla_id, start_time, due_time, sla_status) " +
            "VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL ? HOUR), 'ACTIVE')",
            grievanceId,
            slaId,
            hours
        );

        return "SLA tracking started successfully";
    }

    // Complete SLA tracking
    @Transactional
    public String completeTracking(Integer grievanceId) {

        int updated = jdbcTemplate.update(
            "UPDATE grievance_sla_tracking " +
            "SET completed_time = NOW(), sla_status = 'COMPLETED' " +
            "WHERE grievance_id = ? AND sla_status = 'ACTIVE'",
            grievanceId
        );

        if (updated == 0) {
            throw new RuntimeException(
                "Active SLA tracking not found"
            );
        }

        return "SLA tracking completed successfully";
    }

    public Map<String, Object> getTracking(Integer grievanceId) {

        return jdbcTemplate.queryForMap(
            "SELECT t.*, s.priority, s.resolution_hours, " +
            "CASE " +
            "WHEN t.sla_status = 'COMPLETED' THEN 'COMPLETED' " +
            "WHEN t.due_time < NOW() THEN 'BREACHED' " +
            "ELSE 'ACTIVE' END AS current_sla_status " +
            "FROM grievance_sla_tracking t " +
            "JOIN grievance_sla s ON s.id = t.sla_id " +
            "WHERE t.grievance_id = ?",
            grievanceId
        );
    }
}
