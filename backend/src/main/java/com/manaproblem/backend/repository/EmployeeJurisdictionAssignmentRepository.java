
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.EmployeeJurisdictionAssignmentBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeJurisdictionAssignmentRepository
        extends JpaRepository<EmployeeJurisdictionAssignmentBO, Long> {

    List<EmployeeJurisdictionAssignmentBO>
        findByEmployeeProfileId(Long employeeProfileId);

    List<EmployeeJurisdictionAssignmentBO>
        findByEmployeeProfileIdAndAssignmentStatus(
            Long employeeProfileId, String assignmentStatus);

    List<EmployeeJurisdictionAssignmentBO>
        findByDistrictIdAndAssignmentStatus(
            Long districtId, String assignmentStatus);

    List<EmployeeJurisdictionAssignmentBO>
        findByMandalIdAndAssignmentStatus(
            Long mandalId, String assignmentStatus);

    List<EmployeeJurisdictionAssignmentBO>
        findByLocalBodyIdAndAssignmentStatus(
            Long localBodyId, String assignmentStatus);

    List<EmployeeJurisdictionAssignmentBO>
        findByVillageIdAndAssignmentStatus(
            Long villageId, String assignmentStatus);

    List<EmployeeJurisdictionAssignmentBO>
        findByWardIdAndAssignmentStatus(
            Long wardId, String assignmentStatus);


List<EmployeeJurisdictionAssignmentBO>
    findByStateIdAndAssignmentStatus(
        Long stateId, String assignmentStatus);

}
