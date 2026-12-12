
package com.manaproblem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceBO;
import java.util.*;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

@Repository
public interface GrievanceRepository
        extends JpaRepository<GrievanceBO, Integer> {

    Optional<GrievanceBO> findByGrievanceId(String grievanceId);

    List<GrievanceBO> findAllByUser_Id(Long userId);

    List<GrievanceBO> findAllByDepartmentIgnoreCase(String department);

    @Query("SELECT COUNT(DISTINCT g.department) FROM GrievanceBO g WHERE g.department IS NOT NULL AND g.department <> ''")
    long countDistinctDepartments();

    long countByDepartmentIgnoreCase(String department);

long countByUser_Id(Long userId);

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT g FROM GrievanceBO g WHERE g.id = :id")
Optional<GrievanceBO> findByIdForUpdate(@Param("id") Integer id);
}
