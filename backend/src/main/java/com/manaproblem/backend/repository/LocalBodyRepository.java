
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.LocalBodyBO;

public interface LocalBodyRepository extends JpaRepository<LocalBodyBO, Long> {

    List<LocalBodyBO> findByDistrict_Id(Long districtId);

    List<LocalBodyBO> findByMandal_Id(Long mandalId);

    List<LocalBodyBO> findByDistrict_IdAndActiveTrue(Long districtId);

    List<LocalBodyBO> findByDistrict_IdAndLocalBodyTypeIgnoreCase(
        Long districtId, String localBodyType
    );

    boolean existsByLocalBodyNameIgnoreCaseAndDistrict_IdAndLocalBodyTypeIgnoreCase(
        String name, Long districtId, String type
    );
}
