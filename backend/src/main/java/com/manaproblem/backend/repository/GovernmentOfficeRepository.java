
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GovernmentOfficeBO;

@Repository
public interface GovernmentOfficeRepository
        extends JpaRepository<GovernmentOfficeBO, Long> {

    Optional<GovernmentOfficeBO> findByOfficeCode(String officeCode);

    boolean existsByOfficeCode(String officeCode);

    List<GovernmentOfficeBO> findByOfficeStatusOrderByOfficeNameAsc(String status);

    List<GovernmentOfficeBO> findByOfficeLevelIgnoreCase(String officeLevel);

    List<GovernmentOfficeBO> findByState_Id(Long stateId);

    List<GovernmentOfficeBO> findByDistrict_Id(Long districtId);

    List<GovernmentOfficeBO> findByMandal_Id(Long mandalId);

    List<GovernmentOfficeBO> findByLocalBody_Id(Long localBodyId);

    List<GovernmentOfficeBO> findByParentOffice_Id(Long parentOfficeId);
}
