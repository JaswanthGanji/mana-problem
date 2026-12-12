
package com.manaproblem.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.ServiceRequestAssignmentBO;
import com.manaproblem.backend.bo.ServiceRequestBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.ServiceRequestAssignmentRepository;
import com.manaproblem.backend.repository.ServiceRequestRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.ServiceRequestAssignmentVO;

@Service
public class ServiceRequestAssignmentService {

    private final ServiceRequestAssignmentRepository assignmentRepository;
    private final ServiceRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final ServiceRequestSlaService serviceRequestSlaService;

   
public ServiceRequestAssignmentService(
        ServiceRequestAssignmentRepository assignmentRepository,
        ServiceRequestRepository requestRepository,
        UserRepository userRepository,
        NotificationService notificationService,
        AuditLogService auditLogService,
        ServiceRequestSlaService serviceRequestSlaService) {

    this.assignmentRepository = assignmentRepository;
    this.requestRepository = requestRepository;
    this.userRepository = userRepository;
    this.notificationService = notificationService;
    this.auditLogService = auditLogService;
    this.serviceRequestSlaService = serviceRequestSlaService;
}


    // Admin assigns a service request to an employee
    @Transactional
    public ServiceRequestAssignmentVO assignRequest(
            Long requestId,
            Long employeeId,
            String remarks,
            String adminEmail) {

        UserBO admin = getUser(adminEmail);

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only admin can assign requests");
        }

        ServiceRequestBO request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Service request not found"));

        if ("Completed".equalsIgnoreCase(request.getStatus())
                || "Rejected".equalsIgnoreCase(request.getStatus())) {
            throw new RuntimeException(
                    "Completed or rejected requests cannot be assigned");
        }

        UserBO employee = userRepository.findById(employeeId)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        if (!"EMPLOYEE".equalsIgnoreCase(employee.getRole())) {
            throw new RuntimeException("Selected user is not an employee");
        }

        // Close any previous active assignment
        List<ServiceRequestAssignmentBO> activeAssignments =
                assignmentRepository.findByServiceRequest_IdAndStatusIn(
                        requestId,
                        List.of("ASSIGNED", "IN_PROGRESS"));

        for (ServiceRequestAssignmentBO oldAssignment : activeAssignments) {
            oldAssignment.setStatus("TRANSFERRED");
            oldAssignment.setRemarks("Reassigned by admin");
            assignmentRepository.save(oldAssignment);
        }

        ServiceRequestAssignmentBO assignment =
                new ServiceRequestAssignmentBO();

        assignment.setServiceRequest(request);
        assignment.setEmployee(employee);
        assignment.setAssignedBy(admin);
        assignment.setStatus("ASSIGNED");
        assignment.setRemarks(remarks);

        ServiceRequestAssignmentBO saved =
                assignmentRepository.save(assignment);

        request.setStatus("Under Review");
        requestRepository.save(request);

        // Automatically create SLA when request is assigned
serviceRequestSlaService.createSla(
        request.getId(),
        adminEmail
);

        notificationService.createNotification(
                employee.getId(),
                "New Service Request Assigned",
                "Service request " + request.getRequestNumber()
                        + " has been assigned to you.",
                "SERVICE_REQUEST",
                null
        );

        notificationService.createNotification(
                request.getCitizen().getId(),
                "Service Request Assigned",
                "Your request " + request.getRequestNumber()
                        + " has been assigned to a department employee.",
                "SERVICE_REQUEST",
                null
        );

        auditLogService.recordAction(
                admin.getId(),
                adminEmail,
                admin.getRole(),
                "SERVICE_REQUEST",
                "ASSIGN",
                "Request " + request.getRequestNumber()
                        + " assigned to employee " + employee.getFullName(),
                request.getRequestNumber()
        );

        return convertToVO(saved);
    }

    // Employee: view their assigned requests
    @Transactional(readOnly = true)
    public List<ServiceRequestAssignmentVO> getMyAssignments(
            String employeeEmail) {

        UserBO employee = getUser(employeeEmail);

        if (!"EMPLOYEE".equalsIgnoreCase(employee.getRole())) {
            throw new RuntimeException("Only employees can view assignments");
        }

        return assignmentRepository
                .findByEmployee_IdOrderByAssignedAtDesc(employee.getId())
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    // Admin: view all assignments
    @Transactional(readOnly = true)
    public List<ServiceRequestAssignmentVO> getAllAssignments(
            String adminEmail) {

        UserBO admin = getUser(adminEmail);

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only admin can view all assignments");
        }

        return assignmentRepository.findAllByOrderByAssignedAtDesc()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    // Employee: update their own assignment progress
    @Transactional
    public ServiceRequestAssignmentVO updateAssignmentStatus(
            Long assignmentId,
            String status,
            String remarks,
            String employeeEmail) {

        UserBO employee = getUser(employeeEmail);

        if (!"EMPLOYEE".equalsIgnoreCase(employee.getRole())) {
            throw new RuntimeException("Only employees can update assignments");
        }

        ServiceRequestAssignmentBO assignment =
                assignmentRepository
                        .findByIdAndEmployee_Id(assignmentId, employee.getId())
                        .orElseThrow(() ->
                                new RuntimeException("Assignment not found"));

        if (!"ASSIGNED".equals(assignment.getStatus())
                && !"IN_PROGRESS".equals(assignment.getStatus())) {
            throw new RuntimeException(
                    "This assignment is no longer active");
        }

        if (!List.of("IN_PROGRESS", "COMPLETED").contains(status)) {
            throw new RuntimeException("Invalid assignment status");
        }

        assignment.setStatus(status);
        assignment.setRemarks(remarks);

        ServiceRequestBO request = assignment.getServiceRequest();

        if ("IN_PROGRESS".equals(status)) {
            request.setStatus("Under Review");
        } else {
    request.setStatus("Completed");
    serviceRequestSlaService.completeSla(request.getId());
}

        requestRepository.save(request);

        ServiceRequestAssignmentBO saved =
                assignmentRepository.save(assignment);

        notificationService.createNotification(
                request.getCitizen().getId(),
                "Service Request Progress Updated",
                "Your request " + request.getRequestNumber()
                        + " is now " + status + ".",
                "SERVICE_REQUEST",
                null
        );

        auditLogService.recordAction(
                employee.getId(),
                employeeEmail,
                employee.getRole(),
                "SERVICE_REQUEST",
                "UPDATE_PROGRESS",
                "Request " + request.getRequestNumber()
                        + " updated to " + status,
                request.getRequestNumber()
        );

        return convertToVO(saved);
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private ServiceRequestAssignmentVO convertToVO(
            ServiceRequestAssignmentBO assignment) {

        ServiceRequestAssignmentVO vo =
                new ServiceRequestAssignmentVO();

        ServiceRequestBO request = assignment.getServiceRequest();

        vo.setId(assignment.getId());
        vo.setServiceRequestId(request.getId());
        vo.setRequestNumber(request.getRequestNumber());
        vo.setServiceName(request.getServiceName());
        vo.setDepartment(request.getDepartment());
        vo.setRequestStatus(request.getStatus());

        vo.setEmployeeId(assignment.getEmployee().getId());
        vo.setEmployeeName(assignment.getEmployee().getFullName());

        vo.setStatus(assignment.getStatus());
        vo.setRemarks(assignment.getRemarks());

        if (assignment.getAssignedBy() != null) {
            vo.setAssignedByName(assignment.getAssignedBy().getFullName());
        }

        vo.setAssignedAt(assignment.getAssignedAt());
        vo.setUpdatedAt(assignment.getUpdatedAt());

        return vo;
    }
}
