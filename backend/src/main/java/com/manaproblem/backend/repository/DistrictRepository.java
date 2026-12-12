
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.DistrictBO;

public interface DistrictRepository extends JpaRepository<DistrictBO, Long> {

    List<DistrictBO> findByState_Id(Long stateId);

    List<DistrictBO> findByState_IdAndActiveTrueOrderByDistrictNameAsc(Long stateId);

    Optional<DistrictBO> findByIdAndState_Id(Long id, Long stateId);

    boolean existsByDistrictNameIgnoreCaseAndState_Id(
        String districtName, Long stateId
    );

    List<DistrictBO> findByActiveTrueOrderByDistrictNameAsc();

    Optional<DistrictBO> findByDistrictNameIgnoreCaseAndState_IdAndActiveTrue(
        String districtName, Long stateId);
}
