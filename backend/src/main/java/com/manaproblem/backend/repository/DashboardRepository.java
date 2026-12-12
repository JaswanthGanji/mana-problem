
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceBO;

@Repository
public interface DashboardRepository
        extends JpaRepository<GrievanceBO, Integer> {

    @Query("SELECT COUNT(g) FROM GrievanceBO g")
    Long countTotalGrievances();

    @Query("SELECT g.status, COUNT(g) FROM GrievanceBO g GROUP BY g.status")
    List<Object[]> getStatusWiseCounts();

    @Query("SELECT g.category, COUNT(g) FROM GrievanceBO g GROUP BY g.category")
    List<Object[]> getCategoryWiseCounts();

    @Query("SELECT g.priority, COUNT(g) FROM GrievanceBO g GROUP BY g.priority")
    List<Object[]> getPriorityWiseCounts();

    @Query("SELECT g.district, COUNT(g) FROM GrievanceBO g GROUP BY g.district")
    List<Object[]> getDistrictWiseCounts();
}
