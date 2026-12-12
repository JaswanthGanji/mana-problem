
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceStatusHistoryBO;

@Repository
public interface GrievanceStatusHistoryRepository
        extends JpaRepository<GrievanceStatusHistoryBO, Long> {

    List<GrievanceStatusHistoryBO>
        findByGrievanceIdOrderByChangedAtDesc(Integer grievanceId);
}
