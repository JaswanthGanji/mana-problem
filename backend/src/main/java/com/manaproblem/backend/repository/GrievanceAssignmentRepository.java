
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceAssignmentBO;

@Repository
public interface GrievanceAssignmentRepository
        extends JpaRepository<GrievanceAssignmentBO, Long> {

    List<GrievanceAssignmentBO>
            findByGrievanceIdOrderByAssignedAtDesc(Integer grievanceId);

    List<GrievanceAssignmentBO>
            findByEmployeeProfileIdOrderByAssignedAtDesc(
                    Long employeeProfileId);

    List<GrievanceAssignmentBO>
            findByAssignmentStatusOrderByAssignedAtDesc(String status);

    boolean existsByGrievanceIdAndAssignmentStatusIn(
            Integer grievanceId,
            List<String> statuses);

    long countByEmployeeProfileId(Long employeeProfileId);

    long countByEmployeeProfileIdAndAssignmentStatusIn(
            Long employeeProfileId,
            List<String> statuses);

    List<GrievanceAssignmentBO>
            findByEmployeeProfileIdAndAssignmentStatusIn(
                    Long employeeProfileId,
                    List<String> statuses);
}
