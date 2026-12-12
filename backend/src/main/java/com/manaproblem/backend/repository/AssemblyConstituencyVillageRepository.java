
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.AssemblyConstituencyVillageBO;

public interface AssemblyConstituencyVillageRepository
        extends JpaRepository<AssemblyConstituencyVillageBO, Long> {

    List<AssemblyConstituencyVillageBO> findByConstituency_Id(Long constituencyId);

    List<AssemblyConstituencyVillageBO> findByVillage_Id(Long villageId);

    boolean existsByConstituency_IdAndVillage_Id(
        Long constituencyId, Long villageId
    );
}
