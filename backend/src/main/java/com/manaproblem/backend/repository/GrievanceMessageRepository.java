
package com.manaproblem.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.manaproblem.backend.bo.GrievanceMessageBO;

@Repository
public interface GrievanceMessageRepository
        extends JpaRepository<GrievanceMessageBO, Long> {

    List<GrievanceMessageBO>
        findByGrievance_IdOrderByCreatedAtAsc(Integer grievanceId);
}
