
package com.manaproblem.backend.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.EmployeeAvailabilityBO;
import com.manaproblem.backend.bo.EmployeeProfileBO;
import com.manaproblem.backend.repository.EmployeeAvailabilityRepository;
import com.manaproblem.backend.repository.EmployeeProfileRepository;
import com.manaproblem.backend.repository.GrievanceAssignmentRepository;
import com.manaproblem.backend.vo.EmployeeWorkloadVO;

@Service
public class EmployeeWorkloadService {

    private final EmployeeProfileRepository employeeProfileRepository;
    private final EmployeeAvailabilityRepository availabilityRepository;
    private final GrievanceAssignmentRepository assignmentRepository;

    private static final List<String> ACTIVE_STATUSES =
            List.of("ACTIVE");

    private static final List<String> ACCEPTED_STATUSES =
            List.of("ACCEPTED");

    public EmployeeWorkloadService(
            EmployeeProfileRepository employeeProfileRepository,
            EmployeeAvailabilityRepository availabilityRepository,
            GrievanceAssignmentRepository assignmentRepository) {

        this.employeeProfileRepository = employeeProfileRepository;
        this.availabilityRepository = availabilityRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public List<EmployeeWorkloadVO> getAllEmployeeWorkloads() {

        List<EmployeeProfileBO> employees =
                employeeProfileRepository.findAll();

        return employees.stream()
                .map(this::convertToVO)
                .sorted(
                    Comparator.comparingLong(
                        EmployeeWorkloadVO::getTotalWorkload
                    ).thenComparing(
                        vo -> vo.getEmployeeCode() == null
                                ? ""
                                : vo.getEmployeeCode()
                    )
                )
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeWorkloadVO getEmployeeWorkload(
            Long employeeProfileId) {

        EmployeeProfileBO employee =
                employeeProfileRepository.findById(employeeProfileId)
                        .orElseThrow(() ->
                                new RuntimeException("Employee not found"));

        return convertToVO(employee);
    }

    private EmployeeWorkloadVO convertToVO(
            EmployeeProfileBO employee) {

        EmployeeWorkloadVO vo = new EmployeeWorkloadVO();

        long activeCount =
                assignmentRepository
                        .countByEmployeeProfileIdAndAssignmentStatusIn(
                                employee.getId(),
                                ACTIVE_STATUSES
                        );

        long acceptedCount =
                assignmentRepository
                        .countByEmployeeProfileIdAndAssignmentStatusIn(
                                employee.getId(),
                                ACCEPTED_STATUSES
                        );

        String availabilityStatus =
                availabilityRepository
                        .findTopByEmployeeProfile_IdAndEffectiveToIsNullOrderByEffectiveFromDesc(
                                employee.getId()
                        )
                        .map(EmployeeAvailabilityBO::getAvailabilityStatus)
                        .orElse("AVAILABLE");

        vo.setEmployeeProfileId(employee.getId());
        vo.setEmployeeCode(employee.getEmployeeCode());
        vo.setDesignation(employee.getDesignation());
        vo.setEmploymentStatus(employee.getEmploymentStatus());
        vo.setAvailabilityStatus(availabilityStatus);
        vo.setActiveAssignments(activeCount);
        vo.setAcceptedAssignments(acceptedCount);
        vo.setTotalWorkload(activeCount + acceptedCount);

        return vo;
    }
}
