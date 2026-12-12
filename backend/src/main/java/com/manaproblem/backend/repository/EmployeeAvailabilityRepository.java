
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.EmployeeAvailabilityBO;

@Repository
public interface EmployeeAvailabilityRepository
        extends JpaRepository<EmployeeAvailabilityBO, Long> {

    List<EmployeeAvailabilityBO>
        findByEmployeeProfile_IdOrderByEffectiveFromDesc(Long employeeProfileId);

    Optional<EmployeeAvailabilityBO>
        findTopByEmployeeProfile_IdAndEffectiveToIsNullOrderByEffectiveFromDesc(
            Long employeeProfileId
        );

    List<EmployeeAvailabilityBO>
        findByAvailabilityStatusOrderByEffectiveFromDesc(String status);

    List<EmployeeAvailabilityBO>
        findAllByOrderByEffectiveFromDesc();
}
