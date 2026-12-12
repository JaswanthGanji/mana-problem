
package com.manaproblem.backend.service;

import java.time.LocalDateTime;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.EmployeeProfileBO;
import com.manaproblem.backend.bo.GrievanceAssignmentBO;
import com.manaproblem.backend.bo.GrievanceAssignmentHistoryBO;
import com.manaproblem.backend.bo.GrievanceBO;
import com.manaproblem.backend.bo.GrievanceSlaBO;
import com.manaproblem.backend.bo.GrievanceSlaRuleBO;
import com.manaproblem.backend.bo.UserBO;

import com.manaproblem.backend.repository.EmployeeProfileRepository;
import com.manaproblem.backend.repository.GrievanceAssignmentHistoryRepository;
import com.manaproblem.backend.repository.GrievanceAssignmentRepository;
import com.manaproblem.backend.repository.GrievanceRepository;
import com.manaproblem.backend.repository.GrievanceSlaRepository;
import com.manaproblem.backend.repository.GrievanceSlaRuleRepository;
import com.manaproblem.backend.repository.UserRepository;

import com.manaproblem.backend.vo.GrievanceSlaVO;

@Service
@Transactional
public class GrievanceSlaService {

    private final GrievanceSlaRepository slaRepository;
    private final GrievanceRepository grievanceRepository;
    private final GrievanceSlaRuleRepository ruleRepository;

    @Autowired
    private GrievanceAssignmentRepository assignmentRepository;

    @Autowired
    private GrievanceAssignmentHistoryRepository historyRepository;

    @Autowired
    private EmployeeProfileRepository employeeProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
private NotificationService notificationService;

    // Level 1 is immediate after SLA breach.
    // Level 2 and Level 3 wait for the configured hours
    // after the previous escalation assignment.
    @Value("${mana.escalation.level2-hours:24}")
    private long level2Hours;

    @Value("${mana.escalation.level3-hours:48}")
    private long level3Hours;

    public GrievanceSlaService(
            GrievanceSlaRepository slaRepository,
            GrievanceRepository grievanceRepository,
            GrievanceSlaRuleRepository ruleRepository) {

        this.slaRepository = slaRepository;
        this.grievanceRepository = grievanceRepository;
        this.ruleRepository = ruleRepository;
    }

    public GrievanceSlaVO createSla(Integer grievanceId) {

        if (slaRepository.existsByGrievance_Id(grievanceId)) {
            throw new RuntimeException(
                    "SLA already exists for this grievance");
        }

        GrievanceBO grievance = grievanceRepository.findById(grievanceId)
                .orElseThrow(() ->
                        new RuntimeException("Grievance not found"));

        String category = grievance.getCategory();
        String priority = grievance.getPriority();

        if (category == null || priority == null) {
            throw new RuntimeException(
                    "Grievance category and priority are required");
        }

        GrievanceSlaRuleBO rule = ruleRepository
                .findByCategoryIgnoreCaseAndPriorityIgnoreCaseAndActiveTrue(
                        category, priority)
                .orElseThrow(() -> new RuntimeException(
                        "No active SLA rule found for this category and priority"));

        LocalDateTime now = LocalDateTime.now();

        GrievanceSlaBO sla = new GrievanceSlaBO();
        sla.setGrievance(grievance);
        sla.setTargetHours(rule.getTargetHours());
        sla.setStartedAt(now);
        sla.setDueAt(now.plusHours(rule.getTargetHours()));
        sla.setSlaStatus("ON_TRACK");
        sla.setEscalationLevel(0);

        return convertToVO(slaRepository.save(sla));
    }

    @Transactional(readOnly = true)
    public GrievanceSlaVO getSlaByGrievance(Integer grievanceId) {

        GrievanceSlaBO sla = slaRepository
                .findByGrievance_Id(grievanceId)
                .orElseThrow(() ->
                        new RuntimeException("SLA not found"));

        return convertToVO(sla);
    }

    @Transactional(readOnly = true)
    public List<GrievanceSlaVO> getAllSla() {

        return slaRepository.findAll()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    public List<GrievanceSlaVO> getOverdueSla() {

        List<GrievanceSlaBO> overdueRecords =
                slaRepository.findByDueAtBeforeAndSlaStatusIn(
                        LocalDateTime.now(),
                        List.of("ON_TRACK"));

        overdueRecords.forEach(
                sla -> sla.setSlaStatus("BREACHED"));

        slaRepository.saveAll(overdueRecords);

        return overdueRecords.stream()
                .map(this::convertToVO)
                .toList();
    }

    public GrievanceSlaVO completeSla(Integer grievanceId) {

        GrievanceSlaBO sla = slaRepository
                .findByGrievance_Id(grievanceId)
                .orElseThrow(() ->
                        new RuntimeException("SLA not found"));

        if (sla.getResolvedAt() != null) {
            throw new RuntimeException("SLA is already completed");
        }

        LocalDateTime now = LocalDateTime.now();

        sla.setResolvedAt(now);

        sla.setSlaStatus(
                now.isAfter(sla.getDueAt())
                        ? "BREACHED"
                        : "COMPLETED");

        return convertToVO(slaRepository.save(sla));
    }

    // LEVEL 1, LEVEL 2 AND LEVEL 3 AUTOMATIC ESCALATION

    public void processEscalations() {

        List<GrievanceSlaBO> breachedSlas =
                slaRepository.findBySlaStatusOrderByDueAtAsc("BREACHED");

        for (GrievanceSlaBO sla : breachedSlas) {

            if (sla.getResolvedAt() != null) {
                continue;
            }

            Integer currentLevel = sla.getEscalationLevel();

            if (currentLevel == null || currentLevel >= 3) {
                continue;
            }

            Integer grievanceId = sla.getGrievance().getId();

            List<GrievanceAssignmentBO> assignments =
                    assignmentRepository
                            .findByGrievanceIdOrderByAssignedAtDesc(grievanceId);

            Optional<GrievanceAssignmentBO> activeAssignment =
                    assignments.stream()
                            .filter(a ->
                                    "ACTIVE".equals(a.getAssignmentStatus())
                                    || "ACCEPTED".equals(a.getAssignmentStatus()))
                            .findFirst();

            if (activeAssignment.isEmpty()) {
                continue;
            }

            GrievanceAssignmentBO oldAssignment =
                    activeAssignment.get();

            if (!isEscalationTimeReached(oldAssignment, currentLevel)) {
                continue;
            }

            EmployeeProfileBO employee =
                    employeeProfileRepository
                            .findById(oldAssignment.getEmployeeProfileId())
                            .orElse(null);

            if (employee == null ||
                    employee.getReportingManagerUserId() == null) {
                continue;
            }

            EmployeeProfileBO manager =
                    employeeProfileRepository
                            .findByUserId(employee.getReportingManagerUserId())
                            .orElse(null);

            if (manager == null ||
                    !"ACTIVE".equalsIgnoreCase(manager.getEmploymentStatus()) ||
                    manager.getId().equals(oldAssignment.getEmployeeProfileId())) {
                continue;
            }

            if (assignments.stream().anyMatch(a ->
                    a.getEmployeeProfileId().equals(manager.getId())
                    && ("ACTIVE".equals(a.getAssignmentStatus())
                    || "ACCEPTED".equals(a.getAssignmentStatus())))) {
                continue;
            }

            List<UserBO> systemUsers =
                    userRepository.findByRole("SYSTEM");

            if (systemUsers.size() != 1) {
                throw new IllegalStateException(
                        "Exactly one SYSTEM user must exist for automatic escalation");
            }

            Long systemUserId = systemUsers.get(0).getId();

            LocalDateTime now = LocalDateTime.now();

            oldAssignment.setAssignmentStatus("ESCALATED");
            oldAssignment.setTransferReason(
                    "Automatically escalated due to SLA breach");

            assignmentRepository.save(oldAssignment);

            GrievanceAssignmentBO newAssignment =
                    new GrievanceAssignmentBO();

            newAssignment.setGrievanceId(grievanceId);
            newAssignment.setEmployeeProfileId(manager.getId());
            newAssignment.setAssignedByUserId(systemUserId);
            newAssignment.setAssignmentType("ESCALATION");
            newAssignment.setAssignmentStatus("ACTIVE");
            newAssignment.setAssignedAt(now);

            newAssignment.setAssignmentRemarks(
                    "Level " + (currentLevel + 1)
                    + " automatic escalation due to SLA breach");

            GrievanceAssignmentBO savedAssignment =
                    assignmentRepository.save(newAssignment);

            GrievanceAssignmentHistoryBO history =
                    new GrievanceAssignmentHistoryBO();

            history.setAssignmentId(savedAssignment.getId());
            history.setActionType("ESCALATED");
            history.setPreviousEmployeeProfileId(
                    oldAssignment.getEmployeeProfileId());
            history.setNewEmployeeProfileId(manager.getId());
            history.setActionByUserId(systemUserId);

            history.setActionReason(
                    "Level " + (currentLevel + 1)
                    + " automatic escalation due to SLA breach");

            historyRepository.save(history);

            sla.setEscalationLevel(currentLevel + 1);
            slaRepository.save(sla);

            notificationService.createNotification(
        manager.getUserId(),
        "Grievance Escalated To You",
        "Level " + (currentLevel + 1)
                + " escalation: Grievance "
                + sla.getGrievance().getGrievanceId()
                + " has been assigned to you due to SLA breach.",
        "ESCALATION",
        grievanceId
);
        }
    }

    private boolean isEscalationTimeReached(
            GrievanceAssignmentBO assignment,
            Integer currentLevel) {

        if (currentLevel == 0) {
            return true;
        }

        if (assignment.getAssignedAt() == null) {
            return false;
        }

        LocalDateTime eligibleTime;

        if (currentLevel == 1) {
            eligibleTime =
                    assignment.getAssignedAt().plusHours(level2Hours);
        } else if (currentLevel == 2) {
            eligibleTime =
                    assignment.getAssignedAt().plusHours(level3Hours);
        } else {
            return false;
        }

        return !LocalDateTime.now().isBefore(eligibleTime);
    }

    private GrievanceSlaVO convertToVO(GrievanceSlaBO sla) {

        GrievanceSlaVO vo = new GrievanceSlaVO();

        vo.setId(sla.getId());
        vo.setGrievanceId(sla.getGrievance().getId());
        vo.setGrievanceReference(
                sla.getGrievance().getGrievanceId());
        vo.setTargetHours(sla.getTargetHours());
        vo.setStartedAt(sla.getStartedAt());
        vo.setDueAt(sla.getDueAt());
        vo.setResolvedAt(sla.getResolvedAt());
        vo.setSlaStatus(sla.getSlaStatus());
        vo.setEscalationLevel(sla.getEscalationLevel());

        return vo;
    }
}
