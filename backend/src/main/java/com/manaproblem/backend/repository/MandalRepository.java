
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.MandalBO;

public interface MandalRepository extends JpaRepository<MandalBO, Long> {

    List<MandalBO> findByDistrict_Id(Long districtId);

    List<MandalBO> findByDistrict_IdAndActiveTrueOrderByMandalNameAsc(Long districtId);

    Optional<MandalBO> findByIdAndDistrict_Id(Long id, Long districtId);

    boolean existsByMandalNameIgnoreCaseAndDistrict_Id(
        String mandalName, Long districtId
    );

    Optional<MandalBO> findByMandalNameIgnoreCaseAndDistrict_IdAndActiveTrue(
        String mandalName, Long districtId);
}
