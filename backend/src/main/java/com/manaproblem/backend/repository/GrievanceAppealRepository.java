
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceAppealBO;

@Repository
public interface GrievanceAppealRepository
        extends JpaRepository<GrievanceAppealBO, Long> {

    boolean existsByGrievance_IdAndStatus(
            Integer grievanceId, String status);

    List<GrievanceAppealBO> findAllByOrderByCreatedAtDesc();

    List<GrievanceAppealBO> findByCitizen_IdOrderByCreatedAtDesc(
            Long citizenId);

    Optional<GrievanceAppealBO> findByIdAndCitizen_Id(
            Long id, Long citizenId);

    List<GrievanceAppealBO> findByStatusOrderByCreatedAtAsc(
            String status);
}
