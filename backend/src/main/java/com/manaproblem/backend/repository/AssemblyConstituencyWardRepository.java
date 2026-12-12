
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.AssemblyConstituencyWardBO;

public interface AssemblyConstituencyWardRepository
        extends JpaRepository<AssemblyConstituencyWardBO, Long> {

    List<AssemblyConstituencyWardBO> findByConstituency_Id(Long constituencyId);

    List<AssemblyConstituencyWardBO> findByWard_Id(Long wardId);

    boolean existsByConstituency_IdAndWard_Id(
        Long constituencyId, Long wardId
    );
}
