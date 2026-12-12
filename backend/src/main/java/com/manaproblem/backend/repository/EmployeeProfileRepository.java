
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.EmployeeProfileBO;

public interface EmployeeProfileRepository
        extends JpaRepository<EmployeeProfileBO, Long> {

    Optional<EmployeeProfileBO> findByUserId(Long userId);

    Optional<EmployeeProfileBO> findByEmployeeCode(String employeeCode);

    List<EmployeeProfileBO> findByEmploymentStatusOrderByIdDesc(
            String employmentStatus);

    List<EmployeeProfileBO> findByStateId(Long stateId);

    List<EmployeeProfileBO> findByDistrictId(Long districtId);

    List<EmployeeProfileBO> findByMandalId(Long mandalId);

    List<EmployeeProfileBO> findByLocalBodyId(Long localBodyId);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByUserId(Long userId);

    List<EmployeeProfileBO> findByReportingManagerUserId(Long reportingManagerUserId);
    
}
