
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.DepartmentBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DepartmentRepository extends JpaRepository<DepartmentBO, Long> {

    boolean existsByDepartmentNameIgnoreCase(String departmentName);

    List<DepartmentBO> findByActiveTrueOrderByDepartmentNameAsc();

    Optional<DepartmentBO> findByDepartmentNameIgnoreCaseAndActiveTrue(
        String departmentName);
        
}
