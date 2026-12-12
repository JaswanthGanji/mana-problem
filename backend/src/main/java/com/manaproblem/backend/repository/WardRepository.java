
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.WardBO;

public interface WardRepository extends JpaRepository<WardBO, Long> {

    List<WardBO> findByLocalBody_Id(Long localBodyId);

    List<WardBO> findByLocalBody_IdAndActiveTrueOrderByWardNumberAsc(
        Long localBodyId
    );

    boolean existsByWardNumberAndLocalBody_Id(
        String wardNumber, Long localBodyId
    );
}
