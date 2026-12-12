
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.EmployeeDepartmentAssignmentBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeDepartmentAssignmentRepository
        extends JpaRepository<EmployeeDepartmentAssignmentBO, Long> {

    List<EmployeeDepartmentAssignmentBO>
        findByEmployeeProfileId(Long employeeProfileId);

    List<EmployeeDepartmentAssignmentBO>
        findByDepartmentId(Long departmentId);

    List<EmployeeDepartmentAssignmentBO>
        findByAssignmentStatus(String assignmentStatus);

    List<EmployeeDepartmentAssignmentBO>
        findByEmployeeProfileIdAndAssignmentStatus(
            Long employeeProfileId, String assignmentStatus);

    boolean existsByEmployeeProfileIdAndDepartmentIdAndAssignmentStatus(
        Long employeeProfileId, Long departmentId, String assignmentStatus);
}
