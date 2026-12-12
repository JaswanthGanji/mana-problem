
package com.manaproblem.backend.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.GrievanceStatusHistoryBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.GrievanceStatusHistoryRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.GrievanceStatusVO;

@Service
public class GrievanceStatusService {

    private final GrievanceStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    private static final Set<String> VALID_STATUSES = Set.of(
        "SUBMITTED",
        "ASSIGNED",
        "IN_PROGRESS",
        "ON_HOLD",
        "RESOLVED",
        "CLOSED",
        "REOPENED",
        "REJECTED"
    );

    private static final Set<String> EMPLOYEE_ROLES = Set.of(
        "FIELD_OFFICER",
        "SUPERVISOR",
        "DEPARTMENT_HEAD",
        "DISTRICT_LEVEL_AUTHORITY",
        "STATE_LEVEL_AUTHORITY"
    );

    public GrievanceStatusService(
            GrievanceStatusHistoryRepository historyRepository,
            UserRepository userRepository,
            JdbcTemplate jdbcTemplate) {

        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public GrievanceStatusVO updateStatus(
            GrievanceStatusVO vo,
            String email) {

        if (vo.getGrievanceId() == null
                || vo.getNewStatus() == null
                || vo.getNewStatus().isBlank()) {
            throw new RuntimeException(
                "Grievance ID and new status are required"
            );
        }

        String newStatus = vo.getNewStatus().trim().toUpperCase();

        if (!VALID_STATUSES.contains(newStatus)) {
            throw new RuntimeException("Invalid grievance status");
        }

        UserBO user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        String role = String.valueOf(user.getRole())
                .trim().toUpperCase();

        // Lock grievance row to prevent simultaneous status updates.
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT id, status, user_id FROM grievances " +
            "WHERE id = ? FOR UPDATE",
            vo.getGrievanceId()
        );

        if (rows.isEmpty()) {
            throw new RuntimeException("Grievance not found");
        }

        Map<String, Object> grievance = rows.get(0);

        String previousStatus = String.valueOf(
            grievance.get("status")
        ).trim().toUpperCase();

        if (previousStatus.equals(newStatus)) {
            throw new RuntimeException(
                "Grievance already has this status"
            );
        }

        validatePermission(
            role,
            user.getId(),
            grievance,
            vo.getGrievanceId(),
            previousStatus,
            newStatus
        );

        validateTransition(
            previousStatus,
            newStatus,
            role
        );

        if (Set.of("ON_HOLD", "REJECTED", "REOPENED")
                .contains(newStatus)
                && (vo.getChangeReason() == null
                || vo.getChangeReason().isBlank())) {

            throw new RuntimeException(
                "Reason is required for this status change"
            );
        }

        int updated = jdbcTemplate.update(
            "UPDATE grievances SET status = ? WHERE id = ?",
            newStatus,
            vo.getGrievanceId()
        );

        if (updated != 1) {
            throw new RuntimeException(
                "Unable to update grievance status"
            );
        }

        GrievanceStatusHistoryBO history =
                new GrievanceStatusHistoryBO();

        history.setGrievanceId(vo.getGrievanceId());
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setChangedByUserId(user.getId());
        history.setChangeReason(vo.getChangeReason());
        history.setRemarks(vo.getRemarks());

        GrievanceStatusHistoryBO saved =
                historyRepository.save(history);

        return convertToVO(saved);
    }

    private void validatePermission(
            String role,
            Long userId,
            Map<String, Object> grievance,
            Integer grievanceId,
            String previousStatus,
            String newStatus) {

        if ("SUPER_ADMIN".equals(role)) {
            return;
        }

        if ("CITIZEN".equals(role)) {

            Object ownerId = grievance.get("user_id");

            if (ownerId == null
                    || !userId.equals(((Number) ownerId).longValue())) {
                throw new RuntimeException(
                    "You can only update your own grievance"
                );
            }

            if (!"REOPENED".equals(newStatus)) {
                throw new RuntimeException(
                    "Citizens can only request grievance reopening"
                );
            }

            return;
        }

        if (EMPLOYEE_ROLES.contains(role)) {

            Integer assignedCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM grievance_assignments ga " +
                "JOIN employee_profiles ep " +
                "ON ep.id = ga.employee_profile_id " +
                "WHERE ga.grievance_id = ? " +
                "AND ep.user_id = ? " +
                "AND ga.assignment_status IN ('ACTIVE', 'ACCEPTED')",
                Integer.class,
                grievanceId,
                userId
            );

            if (assignedCount == null || assignedCount == 0) {
                throw new RuntimeException(
                    "You are not assigned to this grievance"
                );
            }

            if (!Set.of("IN_PROGRESS", "ON_HOLD", "RESOLVED")
                    .contains(newStatus)) {
                throw new RuntimeException(
                    "You are not allowed to set this status"
                );
            }

            return;
        }

        throw new RuntimeException(
            "You are not authorized to update grievance status"
        );
    }

    private void validateTransition(
            String previous,
            String next,
            String role) {

        boolean allowed = switch (previous) {

            case "SUBMITTED" ->
                Set.of("ASSIGNED", "REJECTED").contains(next);

            case "ASSIGNED" ->
                Set.of("IN_PROGRESS", "ON_HOLD", "REJECTED").contains(next);

            case "IN_PROGRESS" ->
                Set.of("ON_HOLD", "RESOLVED").contains(next);

            case "ON_HOLD" ->
                Set.of("IN_PROGRESS", "REJECTED").contains(next);

            case "RESOLVED" ->
                Set.of("CLOSED", "REOPENED").contains(next);

            case "CLOSED", "REJECTED" ->
                "REOPENED".equals(next);

            default -> false;
        };

        if (!allowed) {
            throw new RuntimeException(
                "Invalid status transition: "
                + previous + " to " + next
            );
        }

        if ("REOPENED".equals(next)
                && !"CITIZEN".equals(role)
                && !"SUPER_ADMIN".equals(role)) {
            throw new RuntimeException(
                "Only the citizen or Super Admin can reopen a grievance"
            );
        }
    }

    public List<GrievanceStatusVO> getHistory(Integer grievanceId) {

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM grievances WHERE id = ?",
            Integer.class,
            grievanceId
        );

        if (count == null || count == 0) {
            throw new RuntimeException("Grievance not found");
        }

        return historyRepository
                .findByGrievanceIdOrderByChangedAtDesc(grievanceId)
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private GrievanceStatusVO convertToVO(
            GrievanceStatusHistoryBO entity) {

        GrievanceStatusVO vo = new GrievanceStatusVO();

        vo.setId(entity.getId());
        vo.setGrievanceId(entity.getGrievanceId());
        vo.setPreviousStatus(entity.getPreviousStatus());
        vo.setNewStatus(entity.getNewStatus());
        vo.setChangedByUserId(entity.getChangedByUserId());
        vo.setChangeReason(entity.getChangeReason());
        vo.setRemarks(entity.getRemarks());
        vo.setChangedAt(entity.getChangedAt());

        return vo;
    }
}
