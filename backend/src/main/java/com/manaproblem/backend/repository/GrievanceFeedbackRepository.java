
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceFeedbackBO;

@Repository
public interface GrievanceFeedbackRepository
        extends JpaRepository<GrievanceFeedbackBO, Long> {

    boolean existsByGrievance_Id(Integer grievanceId);

    Optional<GrievanceFeedbackBO> findByGrievance_Id(Integer grievanceId);

    List<GrievanceFeedbackBO> findAllByOrderByCreatedAtDesc();

    List<GrievanceFeedbackBO> findByCitizen_IdOrderByCreatedAtDesc(Long citizenId);

    @Query("SELECT AVG(f.rating) FROM GrievanceFeedbackBO f")
    Double getAverageRating();

    @Query("SELECT COUNT(f) FROM GrievanceFeedbackBO f")
    Long getTotalFeedbackCount();

    @Query("SELECT AVG(f.rating) FROM GrievanceFeedbackBO f WHERE f.grievance.id = :grievanceId")
    Double getAverageRatingByGrievance(
            @Param("grievanceId") Integer grievanceId);
}
