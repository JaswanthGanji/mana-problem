
package com.manaproblem.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.ServiceRequestBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.ServiceRequestRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.ServiceRequestVO;

@Service
public class ServiceRequestService {

    private final ServiceRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public ServiceRequestService(
            ServiceRequestRepository requestRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            AuditLogService auditLogService) {

        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ServiceRequestVO createRequest(ServiceRequestVO vo, String email) {

        UserBO citizen = getUser(email);

        if (!"CITIZEN".equalsIgnoreCase(citizen.getRole())) {
            throw new RuntimeException("Only citizens can create service requests");
        }

        if (vo.getServiceName() == null || vo.getServiceName().isBlank()
                || vo.getCategory() == null || vo.getCategory().isBlank()
                || vo.getDepartment() == null || vo.getDepartment().isBlank()) {
            throw new RuntimeException("Service name, category and department are required");
        }

        ServiceRequestBO request = new ServiceRequestBO();

        request.setRequestNumber(
                "SR-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase());

        request.setServiceName(vo.getServiceName().trim());
        request.setCategory(vo.getCategory().trim());
        request.setDescription(vo.getDescription());
        request.setDepartment(vo.getDepartment().trim());
        request.setPriority("Medium");
        request.setStatus("Submitted");

        request.setDistrict(vo.getDistrict());
        request.setMandal(vo.getMandal());
        request.setVillage(vo.getVillage());
        request.setAddress(vo.getAddress());
        request.setCitizen(citizen);

        ServiceRequestBO saved = requestRepository.save(request);

        notificationService.createNotification(
                citizen.getId(),
                "Service Request Submitted",
                "Your service request " + saved.getRequestNumber()
                        + " has been submitted successfully.",
                "SERVICE_REQUEST",
                null
        );

        auditLogService.recordAction(
                citizen.getId(),
                email,
                citizen.getRole(),
                "SERVICE_REQUEST",
                "CREATE",
                "Citizen submitted service request " + saved.getRequestNumber(),
                saved.getRequestNumber()
        );

        return convertToVO(saved);
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestVO> getMyRequests(String email) {

        UserBO citizen = getUser(email);

        return requestRepository
                .findByCitizen_IdOrderByCreatedAtDesc(citizen.getId())
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceRequestVO getMyRequest(Long id, String email) {

        UserBO citizen = getUser(email);

        ServiceRequestBO request = requestRepository
                .findByIdAndCitizen_Id(id, citizen.getId())
                .orElseThrow(() ->
                        new RuntimeException("Service request not found"));

        return convertToVO(request);
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestVO> getAllRequests() {

        return requestRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestVO> getRequestsByStatus(String status) {

        return requestRepository.findByStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional
    public ServiceRequestVO updateStatus(
            Long id, String status, String adminEmail) {

        UserBO admin = getUser(adminEmail);

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only admin can update request status");
        }

        ServiceRequestBO request = requestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Service request not found"));

        List<String> allowedStatuses = List.of(
                "Submitted",
                "Under Review",
                "Approved",
                "Rejected",
                "Completed"
        );

        if (status == null || !allowedStatuses.contains(status)) {
            throw new RuntimeException("Invalid service request status");
        }

        String oldStatus = request.getStatus();

        if (status.equals(oldStatus)) {
            return convertToVO(request);
        }

        request.setStatus(status);

        ServiceRequestBO saved = requestRepository.save(request);

        notificationService.createNotification(
                saved.getCitizen().getId(),
                "Service Request Status Updated",
                "Your request " + saved.getRequestNumber()
                        + " status changed from " + oldStatus
                        + " to " + status + ".",
                "SERVICE_REQUEST",
                null
        );

        auditLogService.recordAction(
                admin.getId(),
                adminEmail,
                admin.getRole(),
                "SERVICE_REQUEST",
                "UPDATE_STATUS",
                "Request " + saved.getRequestNumber()
                        + " status changed from " + oldStatus
                        + " to " + status,
                saved.getRequestNumber()
        );

        return convertToVO(saved);
    }

    private UserBO getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private ServiceRequestVO convertToVO(ServiceRequestBO request) {

        ServiceRequestVO vo = new ServiceRequestVO();

        vo.setId(request.getId());
        vo.setRequestNumber(request.getRequestNumber());
        vo.setServiceName(request.getServiceName());
        vo.setCategory(request.getCategory());
        vo.setDescription(request.getDescription());
        vo.setDepartment(request.getDepartment());
        vo.setStatus(request.getStatus());
        vo.setPriority(request.getPriority());
        vo.setDistrict(request.getDistrict());
        vo.setMandal(request.getMandal());
        vo.setVillage(request.getVillage());
        vo.setAddress(request.getAddress());

        if (request.getCitizen() != null) {
            vo.setCitizenId(request.getCitizen().getId());
            vo.setCitizenName(request.getCitizen().getFullName());
        }

        vo.setCreatedAt(request.getCreatedAt());
        vo.setUpdatedAt(request.getUpdatedAt());

        return vo;
    }
}
