
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.*;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeDashboardService {

    private final UserRepository userRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final ServiceRequestAssignmentRepository assignmentRepository;
    private final GrievanceAssignmentRepository grievanceAssignmentRepository;
    private final ServiceRequestDocumentRepository documentRepository;
    private final ServiceRequestApprovalRepository approvalRepository;
    private final ServiceRequestSlaRepository slaRepository;

    public EmployeeDashboardService(
            UserRepository userRepository,
            EmployeeProfileRepository employeeProfileRepository,
            ServiceRequestAssignmentRepository assignmentRepository,
            GrievanceAssignmentRepository grievanceAssignmentRepository,
            ServiceRequestDocumentRepository documentRepository,
            ServiceRequestApprovalRepository approvalRepository,
            ServiceRequestSlaRepository slaRepository) {

        this.userRepository = userRepository;
        this.employeeProfileRepository = employeeProfileRepository;
        this.assignmentRepository = assignmentRepository;
        this.grievanceAssignmentRepository = grievanceAssignmentRepository;
        this.documentRepository = documentRepository;
        this.approvalRepository = approvalRepository;
        this.slaRepository = slaRepository;
    }

    public EmployeeDashboardVO getDashboard(String email) {

        UserBO employee = getEmployee(email);

        // User ID
        Long userId = employee.getId();

        // Employee Profile ID
        EmployeeProfileBO employeeProfile = employeeProfileRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Employee profile not found"));

        Long employeeProfileId = employeeProfile.getId();

        // Service Request assignments use User ID
        List<ServiceRequestAssignmentBO> assignments =
                assignmentRepository.findByEmployee_IdOrderByAssignedAtDesc(
                        userId);

        List<ServiceRequestAssignmentBO> activeAssignments =
                assignments.stream()
                        .filter(a -> List.of("ASSIGNED", "IN_PROGRESS")
                                .contains(a.getStatus()))
                        .toList();

        long completed = assignments.stream()
                .filter(a -> "COMPLETED".equals(a.getStatus()))
                .count();

        long pendingDocuments = activeAssignments.stream()
                .mapToLong(a -> documentRepository
                        .findByServiceRequest_IdOrderByUploadedAtDesc(
                                a.getServiceRequest().getId())
                        .stream()
                        .filter(d -> "PENDING".equals(d.getStatus()))
                        .count())
                .sum();

        long pendingRecommendations = activeAssignments.stream()
                .filter(a -> !approvalRepository
                        .existsByServiceRequest_IdAndApprovalLevelAndAction(
                                a.getServiceRequest().getId(),
                                "EMPLOYEE", "RECOMMEND_APPROVE")
                        && !approvalRepository
                        .existsByServiceRequest_IdAndApprovalLevelAndAction(
                                a.getServiceRequest().getId(),
                                "EMPLOYEE", "RECOMMEND_REJECT"))
                .count();

        // Grievance assignments use Employee Profile ID
        List<GrievanceAssignmentBO> grievanceAssignments =
                grievanceAssignmentRepository
                        .findByEmployeeProfileIdOrderByAssignedAtDesc(
                                employeeProfileId);

        long pendingGrievances = grievanceAssignments.stream()
                .filter(a -> a.getGrievance() != null
                        && !"Resolved".equalsIgnoreCase(
                                a.getGrievance().getStatus()))
                .count();

        EmployeeDashboardVO vo = new EmployeeDashboardVO();

        vo.setEmployeeId(userId);
        vo.setEmployeeName(employee.getFullName());

        vo.setTotalGrievances(
                grievanceAssignmentRepository
                        .countByEmployeeProfileId(employeeProfileId));

        vo.setPendingGrievances(pendingGrievances);

        vo.setTotalServiceRequests(assignments.size());
        vo.setPendingServiceRequests(activeAssignments.size());
        vo.setCompletedServiceRequests(completed);
        vo.setPendingDocuments(pendingDocuments);
        vo.setPendingRecommendations(pendingRecommendations);

        long overdue = activeAssignments.stream()
                .filter(a -> slaRepository
                        .findByServiceRequest_Id(
                                a.getServiceRequest().getId())
                        .map(s -> "OVERDUE".equals(s.getStatus()))
                        .orElse(false))
                .count();

        vo.setOverdueServiceRequests(overdue);

        return vo;
    }

    public List<EmployeeTaskVO> getMyTasks(String email) {

        UserBO employee = getEmployee(email);

        // Service Request assignments use User ID
        return assignmentRepository
                .findByEmployee_IdOrderByAssignedAtDesc(employee.getId())
                .stream()
                .map(this::convertTask)
                .toList();
    }

    private UserBO getEmployee(String email) {

        UserBO employee = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        if (!"EMPLOYEE".equalsIgnoreCase(employee.getRole())) {
            throw new RuntimeException(
                    "Only employees can access dashboard");
        }

        return employee;
    }

    private EmployeeTaskVO convertTask(
            ServiceRequestAssignmentBO assignment) {

        EmployeeTaskVO vo = new EmployeeTaskVO();

        ServiceRequestBO request = assignment.getServiceRequest();

        vo.setAssignmentId(assignment.getId());
        vo.setRequestId(request.getId());
        vo.setRequestNumber(request.getRequestNumber());
        vo.setServiceName(request.getServiceName());
        vo.setDepartment(request.getDepartment());
        vo.setRequestStatus(request.getStatus());
        vo.setAssignmentStatus(assignment.getStatus());
        vo.setRemarks(assignment.getRemarks());
        vo.setAssignedAt(assignment.getAssignedAt());

        return vo;
    }
}
