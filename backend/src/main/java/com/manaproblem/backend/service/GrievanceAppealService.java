
package com.manaproblem.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.GrievanceAppealVO;

@Service
@Transactional
public class GrievanceAppealService {

    private final GrievanceAppealRepository appealRepository;
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public GrievanceAppealService(
            GrievanceAppealRepository appealRepository,
            GrievanceRepository grievanceRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            AuditLogService auditLogService) {

        this.appealRepository = appealRepository;
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    public GrievanceAppealVO submitAppeal(
            Integer grievanceId, String reason, String email) {

        UserBO citizen = getUser(email);

        if (!"CITIZEN".equalsIgnoreCase(citizen.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Citizen access required");
        }

        GrievanceBO grievance = getGrievance(grievanceId);

        if (grievance.getUser() == null ||
                !grievance.getUser().getId().equals(citizen.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot appeal this grievance");
        }

        if (!"Resolved".equalsIgnoreCase(grievance.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only resolved grievances can be appealed");
        }

        if (reason == null || reason.trim().isEmpty()
                || reason.trim().length() > 2000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appeal reason is required and must be within 2000 characters");
        }

        if (appealRepository.existsByGrievance_IdAndStatus(
                grievanceId, "PENDING")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An appeal is already pending for this grievance");
        }

        GrievanceAppealBO appeal = new GrievanceAppealBO();
        appeal.setGrievance(grievance);
        appeal.setCitizen(citizen);
        appeal.setReason(reason.trim());
        appeal.setStatus("PENDING");

        GrievanceAppealBO saved = appealRepository.save(appeal);

        notificationService.createNotification(
                citizen.getId(),
                "Appeal Submitted",
                "Your appeal for grievance "
                        + grievance.getGrievanceId()
                        + " has been submitted.",
                "APPEAL",
                grievanceId
        );

        auditLogService.recordAction(
                citizen.getId(),
                citizen.getEmail(),
                citizen.getRole(),
                "APPEAL",
                "SUBMIT_APPEAL",
                "Appeal submitted for grievance " + grievance.getGrievanceId(),
                String.valueOf(saved.getId())
        );

        return convertToVO(saved);
    }

    public GrievanceAppealVO reviewAppeal(
            Long appealId,
            String decision,
            String remarks,
            String adminEmail) {

        UserBO admin = getUser(adminEmail);

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }

        GrievanceAppealBO appeal = appealRepository.findById(appealId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Appeal not found"));

        if (!"PENDING".equalsIgnoreCase(appeal.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Appeal has already been reviewed");
        }

        if (decision == null ||
                !List.of("APPROVED", "REJECTED")
                        .contains(decision.trim().toUpperCase())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Decision must be APPROVED or REJECTED");
        }

        if (remarks != null && remarks.length() > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Remarks cannot exceed 1000 characters");
        }

        String finalDecision = decision.trim().toUpperCase();

        appeal.setStatus(finalDecision);
        appeal.setReviewedBy(admin);
        appeal.setAdminRemarks(remarks == null ? null : remarks.trim());
        appeal.setReviewedAt(LocalDateTime.now());

        GrievanceBO grievance = appeal.getGrievance();

        if ("APPROVED".equals(finalDecision)) {
            grievance.setStatus("Reopened");
            grievanceRepository.save(grievance);
        }

        GrievanceAppealBO saved = appealRepository.save(appeal);

        notificationService.createNotification(
                appeal.getCitizen().getId(),
                "Appeal " + finalDecision,
                "Your appeal for grievance "
                        + grievance.getGrievanceId()
                        + " has been " + finalDecision.toLowerCase()
                        + (remarks == null || remarks.isBlank()
                            ? "." : ". Remarks: " + remarks.trim()),
                "APPEAL",
                grievance.getId()
        );

        auditLogService.recordAction(
                admin.getId(),
                admin.getEmail(),
                admin.getRole(),
                "APPEAL",
                "REVIEW_APPEAL",
                "Appeal " + finalDecision + " for grievance "
                        + grievance.getGrievanceId(),
                String.valueOf(appealId)
        );

        return convertToVO(saved);
    }

    @Transactional(readOnly = true)
    public List<GrievanceAppealVO> getMyAppeals(String email) {

        UserBO citizen = getUser(email);

        if (!"CITIZEN".equalsIgnoreCase(citizen.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Citizen access required");
        }

        return appealRepository
                .findByCitizen_IdOrderByCreatedAtDesc(citizen.getId())
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GrievanceAppealVO> getAllAppeals(String email) {

        requireAdmin(email);

        return appealRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GrievanceAppealVO> getPendingAppeals(String email) {

        requireAdmin(email);

        return appealRepository
                .findByStatusOrderByCreatedAtAsc("PENDING")
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    private UserBO requireAdmin(String email) {
        UserBO user = getUser(email);

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }

        return user;
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private GrievanceBO getGrievance(Integer id) {
        return grievanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Grievance not found"));
    }

    private GrievanceAppealVO convertToVO(GrievanceAppealBO bo) {

        GrievanceAppealVO vo = new GrievanceAppealVO();

        vo.setId(bo.getId());
        vo.setGrievanceDatabaseId(bo.getGrievance().getId());
        vo.setGrievanceId(bo.getGrievance().getGrievanceId());
        vo.setCitizenName(bo.getCitizen().getFullName());
        vo.setReason(bo.getReason());
        vo.setStatus(bo.getStatus());
        vo.setAdminRemarks(bo.getAdminRemarks());
        vo.setReviewedBy(
                bo.getReviewedBy() == null
                        ? null : bo.getReviewedBy().getFullName());
        vo.setCreatedAt(bo.getCreatedAt());
        vo.setReviewedAt(bo.getReviewedAt());

        return vo;
    }
}
