
package com.manaproblem.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceSlaBO;

@Repository
public interface GrievanceSlaRepository
        extends JpaRepository<GrievanceSlaBO, Long> {

    Optional<GrievanceSlaBO> findByGrievance_Id(Integer grievanceId);

    boolean existsByGrievance_Id(Integer grievanceId);

    List<GrievanceSlaBO> findBySlaStatusOrderByDueAtAsc(String slaStatus);

    List<GrievanceSlaBO> findByDueAtBeforeAndSlaStatusIn(
            LocalDateTime currentTime,
            List<String> statuses
    );

    long countBySlaStatus(String slaStatus);
}
