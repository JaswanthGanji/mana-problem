
package com.manaproblem.backend.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.VillageBO;

public interface VillageRepository extends JpaRepository<VillageBO, Long> {

    List<VillageBO> findByDistrict_Id(Long districtId);

    List<VillageBO> findByMandal_Id(Long mandalId);

    List<VillageBO> findByLocalBody_Id(Long localBodyId);

    List<VillageBO> findByMandal_IdAndActiveTrueOrderByVillageNameAsc(
        Long mandalId
    );

    boolean existsByVillageNameIgnoreCaseAndMandal_Id(
        String villageName, Long mandalId
    );

    Optional<VillageBO> findByVillageNameIgnoreCaseAndMandal_IdAndActiveTrue(
        String villageName, Long mandalId);
}
