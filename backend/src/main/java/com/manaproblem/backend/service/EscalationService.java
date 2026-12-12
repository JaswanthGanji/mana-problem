
package com.manaproblem.backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.EscalationVO;

@Service
public class EscalationService {

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;

    public EscalationService(
            JdbcTemplate jdbcTemplate,
            UserRepository userRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
    }

    @Transactional
    public String createEscalation(EscalationVO vo, String email) {

        if (vo.getGrievanceId() == null
                || vo.getToEmployeeProfileId() == null
                || vo.getEscalationReason() == null
                || vo.getEscalationReason().isBlank()) {
            throw new RuntimeException("Required escalation details are missing");
        }

        UserBO user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String role = String.valueOf(user.getRole()).toUpperCase();

        if (!role.equals("SUPER_ADMIN")
                && !role.equals("SUPERVISOR")
                && !role.equals("DEPARTMENT_HEAD")
                && !role.equals("DISTRICT_LEVEL_AUTHORITY")
                && !role.equals("STATE_LEVEL_AUTHORITY")) {
            throw new RuntimeException("You are not allowed to escalate grievances");
        }

        Integer grievanceCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM grievances WHERE id = ?",
            Integer.class, vo.getGrievanceId()
        );

        if (grievanceCount == null || grievanceCount == 0) {
            throw new RuntimeException("Grievance not found");
        }

        List<Map<String, Object>> targetRows = jdbcTemplate.queryForList(
            "SELECT id FROM employee_profiles " +
            "WHERE id = ? AND employment_status = 'ACTIVE'",
            vo.getToEmployeeProfileId()
        );

        if (targetRows.isEmpty()) {
            throw new RuntimeException("Target employee is not active or not found");
        }

        Integer duplicate = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM grievance_escalations " +
            "WHERE grievance_id = ? AND escalation_status = 'PENDING'",
            Integer.class, vo.getGrievanceId()
        );

        if (duplicate != null && duplicate > 0) {
            throw new RuntimeException(
                "This grievance already has a pending escalation"
            );
        }

        Long fromEmployeeId = null;

        List<Map<String, Object>> currentEmployee = jdbcTemplate.queryForList(
            "SELECT id FROM employee_profiles WHERE user_id = ?",
            user.getId()
        );

        if (!currentEmployee.isEmpty()) {
            fromEmployeeId = ((Number) currentEmployee.get(0).get("id")).longValue();
        }

        Integer level = jdbcTemplate.queryForObject(
            "SELECT COALESCE(MAX(escalation_level), 0) + 1 " +
            "FROM grievance_escalations WHERE grievance_id = ?",
            Integer.class, vo.getGrievanceId()
        );

        jdbcTemplate.update(
            "INSERT INTO grievance_escalations " +
            "(grievance_id, from_employee_profile_id, to_employee_profile_id, " +
            "escalation_level, escalation_reason, escalated_by_user_id, remarks) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)",
            vo.getGrievanceId(),
            fromEmployeeId,
            vo.getToEmployeeProfileId(),
            level,
            vo.getEscalationReason(),
            user.getId(),
            vo.getRemarks()
        );

        return "Grievance escalated successfully";
    }

    @Transactional
    public String resolveEscalation(Long escalationId, String remarks, String email) {

        UserBO user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT e.id, e.to_employee_profile_id, ep.user_id " +
            "FROM grievance_escalations e " +
            "JOIN employee_profiles ep ON ep.id = e.to_employee_profile_id " +
            "WHERE e.id = ? AND e.escalation_status = 'PENDING' FOR UPDATE",
            escalationId
        );

        if (rows.isEmpty()) {
            throw new RuntimeException("Pending escalation not found");
        }

        Long targetUserId = ((Number) rows.get(0).get("user_id")).longValue();
        String role = String.valueOf(user.getRole()).toUpperCase();

        if (!"SUPER_ADMIN".equals(role) && !user.getId().equals(targetUserId)) {
            throw new RuntimeException("Only the assigned authority can resolve this escalation");
        }

        jdbcTemplate.update(
            "UPDATE grievance_escalations " +
            "SET escalation_status = 'RESOLVED', resolved_at = NOW(), remarks = ? " +
            "WHERE id = ?",
            remarks,
            escalationId
        );

        return "Escalation resolved successfully";
    }

    public List<Map<String, Object>> getGrievanceEscalations(Integer grievanceId) {

        return jdbcTemplate.queryForList(
            "SELECT e.*, " +
            "f.employee_code AS from_employee_code, " +
            "t.employee_code AS to_employee_code " +
            "FROM grievance_escalations e " +
            "LEFT JOIN employee_profiles f ON f.id = e.from_employee_profile_id " +
            "JOIN employee_profiles t ON t.id = e.to_employee_profile_id " +
            "WHERE e.grievance_id = ? ORDER BY e.escalation_level DESC",
            grievanceId
        );
    }

    public List<Map<String, Object>> getPendingEscalations(Long employeeProfileId) {

        return jdbcTemplate.queryForList(
            "SELECT e.*, g.grievance_id AS grievance_reference, g.problem " +
            "FROM grievance_escalations e " +
            "JOIN grievances g ON g.id = e.grievance_id " +
            "WHERE e.to_employee_profile_id = ? " +
            "AND e.escalation_status = 'PENDING' " +
            "ORDER BY e.escalated_at ASC",
            employeeProfileId
        );
    }
}
