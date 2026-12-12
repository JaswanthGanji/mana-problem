
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.ConstituencyBO;

public interface ConstituencyRepository
        extends JpaRepository<ConstituencyBO, Long> {

    List<ConstituencyBO> findByState_Id(Long stateId);

    List<ConstituencyBO> findByState_IdAndConstituencyTypeIgnoreCase(
        Long stateId, String constituencyType
    );

    List<ConstituencyBO> findByState_IdAndActiveTrueOrderByConstituencyNameAsc(
        Long stateId
    );

    boolean existsByConstituencyNameIgnoreCaseAndConstituencyTypeIgnoreCaseAndState_Id(
        String name, String type, Long stateId
    );
}
