
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.ServiceRequestApprovalVO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceRequestApprovalService {

    private final ServiceRequestApprovalRepository approvalRepository;
    private final ServiceRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ServiceRequestAssignmentRepository assignmentRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public ServiceRequestApprovalService(
            ServiceRequestApprovalRepository approvalRepository,
            ServiceRequestRepository requestRepository,
            UserRepository userRepository,
            ServiceRequestAssignmentRepository assignmentRepository,
            NotificationService notificationService,
            AuditLogService auditLogService) {

        this.approvalRepository = approvalRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    // EMPLOYEE: Recommend approval or rejection
    @Transactional
    public ServiceRequestApprovalVO employeeRecommendation(
            Long requestId, String action, String remarks, String email) {

        UserBO employee = getUser(email);

        if (!"EMPLOYEE".equalsIgnoreCase(employee.getRole())) {
            throw new RuntimeException("Only employees can recommend approval");
        }

        if (!"RECOMMEND_APPROVE".equals(action)
                && !"RECOMMEND_REJECT".equals(action)) {
            throw new RuntimeException("Invalid recommendation action");
        }

        ServiceRequestBO request = getRequest(requestId);

        boolean assigned = assignmentRepository
                .findByServiceRequest_IdAndStatusIn(
                        requestId, List.of("ASSIGNED", "IN_PROGRESS"))
                .stream()
                .anyMatch(a -> a.getEmployee().getId().equals(employee.getId()));

        if (!assigned) {
            throw new RuntimeException(
                    "You are not assigned to this service request");
        }

        if (!"Under Review".equals(request.getStatus())) {
            throw new RuntimeException(
                    "Request is not in an eligible review status");
        }

        if (approvalRepository.existsByServiceRequest_IdAndApprovalLevelAndAction(
                requestId, "EMPLOYEE", "RECOMMEND_APPROVE")
                || approvalRepository.existsByServiceRequest_IdAndApprovalLevelAndAction(
                requestId, "EMPLOYEE", "RECOMMEND_REJECT")) {
            throw new RuntimeException(
                    "Employee recommendation already submitted");
        }

        if ("RECOMMEND_REJECT".equals(action)
                && (remarks == null || remarks.isBlank())) {
            throw new RuntimeException(
                    "Remarks are required for rejection recommendation");
        }

        ServiceRequestApprovalBO approval = new ServiceRequestApprovalBO();
        approval.setServiceRequest(request);
        approval.setActionBy(employee);
        approval.setAction(action);
        approval.setApprovalLevel("EMPLOYEE");
        approval.setRemarks(remarks);

        ServiceRequestApprovalBO saved = approvalRepository.save(approval);

        notificationService.createNotification(
                request.getCitizen().getId(),
                "Service Request Under Review",
                "Employee recommendation submitted for request "
                        + request.getRequestNumber(),
                "SERVICE_APPROVAL",
                request.getId().intValue());

        notifyAdmins(
                "Service Request Recommendation",
                "Employee recommendation " + action
                        + " received for " + request.getRequestNumber(),
                request.getId().intValue());

        auditLogService.recordAction(
                employee.getId(), email, employee.getRole(),
                "SERVICE_APPROVAL", action,
                "Employee recommendation for " + request.getRequestNumber(),
                String.valueOf(requestId));

        return convertToVO(saved);
    }

    // ADMIN: Final decision
    @Transactional
    public ServiceRequestApprovalVO adminDecision(
            Long requestId, String action, String remarks, String email) {

        UserBO admin = getAdmin(email);

        if (!"APPROVED".equals(action) && !"REJECTED".equals(action)) {
            throw new RuntimeException("Action must be APPROVED or REJECTED");
        }

        ServiceRequestBO request = getRequest(requestId);

        if (!"Under Review".equals(request.getStatus())) {
            throw new RuntimeException(
                    "Request is not in an eligible approval status");
        }

        boolean recommendationExists = approvalRepository
                .existsByServiceRequest_IdAndApprovalLevelAndAction(
                        requestId, "EMPLOYEE", "RECOMMEND_APPROVE")
                || approvalRepository
                .existsByServiceRequest_IdAndApprovalLevelAndAction(
                        requestId, "EMPLOYEE", "RECOMMEND_REJECT");

        if (!recommendationExists) {
            throw new RuntimeException(
                    "Employee recommendation is required before final decision");
        }

        if (approvalRepository.existsByServiceRequest_IdAndApprovalLevelAndAction(
                requestId, "ADMIN", "APPROVED")
                || approvalRepository.existsByServiceRequest_IdAndApprovalLevelAndAction(
                requestId, "ADMIN", "REJECTED")) {
            throw new RuntimeException(
                    "Final decision already submitted");
        }

        if ("REJECTED".equals(action)
                && (remarks == null || remarks.isBlank())) {
            throw new RuntimeException("Remarks are required for rejection");
        }

        request.setStatus(action.equals("APPROVED")
                ? "Approved" : "Rejected");

        requestRepository.save(request);

        ServiceRequestApprovalBO approval = new ServiceRequestApprovalBO();
        approval.setServiceRequest(request);
        approval.setActionBy(admin);
        approval.setAction(action);
        approval.setApprovalLevel("ADMIN");
        approval.setRemarks(remarks);

        ServiceRequestApprovalBO saved = approvalRepository.save(approval);

        notificationService.createNotification(
                request.getCitizen().getId(),
                "Service Request " + action,
                "Your service request " + request.getRequestNumber()
                        + " has been " + action.toLowerCase()
                        + (remarks == null || remarks.isBlank()
                            ? "." : ". Remarks: " + remarks),
                "SERVICE_APPROVAL",
                request.getId().intValue());

        auditLogService.recordAction(
                admin.getId(), email, admin.getRole(),
                "SERVICE_APPROVAL", action,
                "Final decision for " + request.getRequestNumber(),
                String.valueOf(requestId));

        return convertToVO(saved);
    }

    // ADMIN: View all approval history
    public List<ServiceRequestApprovalVO> getAllHistory(String email) {
        getAdmin(email);

        return approvalRepository.findAllByOrderByActionAtDesc()
                .stream().map(this::convertToVO).toList();
    }

    // ADMIN or owning CITIZEN or assigned EMPLOYEE: View request history
    public List<ServiceRequestApprovalVO> getRequestHistory(
            Long requestId, String email) {

        UserBO user = getUser(email);
        ServiceRequestBO request = getRequest(requestId);

        boolean allowed = "ADMIN".equalsIgnoreCase(user.getRole());

        if ("CITIZEN".equalsIgnoreCase(user.getRole())) {
            allowed = request.getCitizen().getId().equals(user.getId());
        }

        if ("EMPLOYEE".equalsIgnoreCase(user.getRole())) {
            allowed = assignmentRepository
                    .findByServiceRequest_IdAndStatusIn(
                            requestId, List.of("ASSIGNED", "IN_PROGRESS"))
                    .stream()
                    .anyMatch(a -> a.getEmployee().getId().equals(user.getId()));
        }

        if (!allowed) {
            throw new RuntimeException("Access denied");
        }

        return approvalRepository
                .findByServiceRequest_IdOrderByActionAtDesc(requestId)
                .stream().map(this::convertToVO).toList();
    }

    private void notifyAdmins(String title, String message, Integer requestId) {
        userRepository.findByRole("ADMIN").forEach(admin ->
                notificationService.createNotification(
                        admin.getId(), title, message,
                        "SERVICE_APPROVAL", requestId));
    }

    private ServiceRequestBO getRequest(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Service request not found"));
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private UserBO getAdmin(String email) {
        UserBO admin = getUser(email);

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only Admin can perform this action");
        }

        return admin;
    }

    private ServiceRequestApprovalVO convertToVO(
            ServiceRequestApprovalBO entity) {

        ServiceRequestApprovalVO vo = new ServiceRequestApprovalVO();

        vo.setId(entity.getId());
        vo.setRequestId(entity.getServiceRequest().getId());
        vo.setRequestNumber(entity.getServiceRequest().getRequestNumber());
        vo.setServiceName(entity.getServiceRequest().getServiceName());
        vo.setAction(entity.getAction());
        vo.setApprovalLevel(entity.getApprovalLevel());
        vo.setRemarks(entity.getRemarks());
        vo.setActionById(entity.getActionBy().getId());
        vo.setActionByName(entity.getActionBy().getFullName());
        vo.setActionByRole(entity.getActionBy().getRole());
        vo.setActionAt(entity.getActionAt());

        return vo;
    }
}
