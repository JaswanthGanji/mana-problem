
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.GovernmentOfficeDepartmentBO;

@Repository
public interface GovernmentOfficeDepartmentRepository
        extends JpaRepository<GovernmentOfficeDepartmentBO, Long> {

    List<GovernmentOfficeDepartmentBO> findByOffice_Id(Long officeId);

    List<GovernmentOfficeDepartmentBO> findByDepartment_Id(Long departmentId);

    List<GovernmentOfficeDepartmentBO> findByAssignmentStatus(String status);

    Optional<GovernmentOfficeDepartmentBO>
        findByOffice_IdAndDepartment_Id(Long officeId, Long departmentId);

    boolean existsByOffice_IdAndDepartment_Id(
        Long officeId, Long departmentId
    );
}
