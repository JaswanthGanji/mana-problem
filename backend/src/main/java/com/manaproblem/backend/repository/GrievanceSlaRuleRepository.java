
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GrievanceSlaRuleBO;

@Repository
public interface GrievanceSlaRuleRepository
        extends JpaRepository<GrievanceSlaRuleBO, Long> {

    Optional<GrievanceSlaRuleBO>
            findByCategoryIgnoreCaseAndPriorityIgnoreCaseAndActiveTrue(
                    String category,
                    String priority
            );

    List<GrievanceSlaRuleBO> findByActiveTrueOrderByCategoryAscPriorityAsc();

    boolean existsByCategoryIgnoreCaseAndPriorityIgnoreCase(
            String category,
            String priority
    );


boolean existsByCategoryIgnoreCaseAndPriorityIgnoreCaseAndIdNot(
        String category,
        String priority,
        Long id
);

}
