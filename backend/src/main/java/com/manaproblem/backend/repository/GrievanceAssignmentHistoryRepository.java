
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceAssignmentHistoryBO;

@Repository
public interface GrievanceAssignmentHistoryRepository
        extends JpaRepository<GrievanceAssignmentHistoryBO, Long> {

    List<GrievanceAssignmentHistoryBO>
        findByAssignmentIdOrderByActionAtDesc(Long assignmentId);
}
