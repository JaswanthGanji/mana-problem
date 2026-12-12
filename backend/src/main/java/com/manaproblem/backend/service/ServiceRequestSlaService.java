
package com.manaproblem.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.ServiceRequestBO;
import com.manaproblem.backend.bo.ServiceRequestSlaBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.ServiceRequestRepository;
import com.manaproblem.backend.repository.ServiceRequestSlaRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.ServiceRequestSlaVO;

@Service
public class ServiceRequestSlaService {

    private final ServiceRequestSlaRepository slaRepository;
    private final ServiceRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    @Value("${mana.service-request.sla-hours:72}")
    private long slaHours;

    @Value("${mana.service-request.escalation-hours:24}")
    private long escalationHours;

    public ServiceRequestSlaService(
            ServiceRequestSlaRepository slaRepository,
            ServiceRequestRepository requestRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            AuditLogService auditLogService) {

        this.slaRepository = slaRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ServiceRequestSlaVO createSla(Long requestId, String adminEmail) {

        UserBO admin = getUser(adminEmail);

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only admin can create SLA");
        }

        ServiceRequestBO request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Service request not found"));

       var existingSla = slaRepository.findByServiceRequest_Id(requestId);

if (existingSla.isPresent()) {
    return convertToVO(existingSla.get());
}

        LocalDateTime now = LocalDateTime.now();

        ServiceRequestSlaBO sla = new ServiceRequestSlaBO();
        sla.setServiceRequest(request);
        sla.setStartTime(now);
        sla.setDueTime(now.plusHours(slaHours));
        sla.setStatus("ACTIVE");
        sla.setEscalationLevel(0);

        ServiceRequestSlaBO saved = slaRepository.save(sla);

        auditLogService.recordAction(
                admin.getId(), adminEmail, admin.getRole(),
                "SERVICE_REQUEST_SLA", "CREATE",
                "SLA created for " + request.getRequestNumber(),
                request.getRequestNumber()
        );

        return convertToVO(saved);
    }

    @Transactional
    public void completeSla(Long requestId) {

        ServiceRequestSlaBO sla = slaRepository
                .findByServiceRequest_Id(requestId)
                .orElseThrow(() -> new RuntimeException("SLA not found"));

        if ("COMPLETED".equals(sla.getStatus())) {
            return;
        }

        sla.setStatus("COMPLETED");
        sla.setCompletedAt(LocalDateTime.now());
        slaRepository.save(sla);
    }

    @Transactional
    public void processOverdueRequests() {

        LocalDateTime now = LocalDateTime.now();

        List<ServiceRequestSlaBO> overdue =
                slaRepository.findByStatusAndDueTimeBefore("ACTIVE", now);

        for (ServiceRequestSlaBO sla : overdue) {

            sla.setStatus("OVERDUE");
            slaRepository.save(sla);

            ServiceRequestBO request = sla.getServiceRequest();

            notificationService.createNotification(
                    request.getCitizen().getId(),
                    "Service Request Delayed",
                    "Your service request " + request.getRequestNumber()
                            + " has crossed its expected completion time.",
                    "SERVICE_REQUEST_SLA",
                    null
            );

            List<UserBO> admins = userRepository.findByRole("ADMIN");

            for (UserBO admin : admins) {
                notificationService.createNotification(
                        admin.getId(),
                        "Service Request SLA Breached",
                        "Request " + request.getRequestNumber()
                                + " has exceeded its SLA deadline.",
                        "SERVICE_REQUEST_SLA",
                        null
                );
            }

            sla.setEscalationLevel(1);
            sla.setLastEscalatedAt(now);
        }
    }

    @Transactional
    public void processEscalations() {

        LocalDateTime now = LocalDateTime.now();

        List<ServiceRequestSlaBO> overdue =
                slaRepository.findByStatusOrderByDueTimeAsc("OVERDUE");

        for (ServiceRequestSlaBO sla : overdue) {

            if (sla.getLastEscalatedAt() == null) {
                continue;
            }

            if (sla.getEscalationLevel() >= 3) {
                continue;
            }

            if (now.isBefore(
                    sla.getLastEscalatedAt().plusHours(escalationHours))) {
                continue;
            }

            int nextLevel = sla.getEscalationLevel() + 1;

            List<UserBO> admins = userRepository.findByRole("ADMIN");

            for (UserBO admin : admins) {
                notificationService.createNotification(
                        admin.getId(),
                        "Service Request Escalation Level " + nextLevel,
                        "Request " + sla.getServiceRequest().getRequestNumber()
                                + " requires escalation review.",
                        "SERVICE_REQUEST_ESCALATION",
                        null
                );
            }

            sla.setEscalationLevel(nextLevel);
            sla.setLastEscalatedAt(now);
            slaRepository.save(sla);
        }
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestSlaVO> getAllSla(String adminEmail) {

        UserBO admin = getUser(adminEmail);

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only admin can view SLA records");
        }

        return slaRepository.findAll()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private ServiceRequestSlaVO convertToVO(ServiceRequestSlaBO sla) {

        ServiceRequestSlaVO vo = new ServiceRequestSlaVO();

        vo.setId(sla.getId());
        vo.setServiceRequestId(sla.getServiceRequest().getId());
        vo.setRequestNumber(sla.getServiceRequest().getRequestNumber());
        vo.setServiceName(sla.getServiceRequest().getServiceName());
        vo.setStartTime(sla.getStartTime());
        vo.setDueTime(sla.getDueTime());
        vo.setCompletedAt(sla.getCompletedAt());
        vo.setStatus(sla.getStatus());
        vo.setEscalationLevel(sla.getEscalationLevel());
        vo.setLastEscalatedAt(sla.getLastEscalatedAt());

        return vo;
    }
}
