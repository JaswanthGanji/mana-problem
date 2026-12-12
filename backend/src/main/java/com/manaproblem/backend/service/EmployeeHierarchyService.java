
package com.manaproblem.backend.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.EmployeeProfileBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.EmployeeProfileRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.EmployeeHierarchyVO;

@Service
public class EmployeeHierarchyService {

    private final EmployeeProfileRepository employeeRepository;
    private final UserRepository userRepository;

    public EmployeeHierarchyService(
            EmployeeProfileRepository employeeRepository,
            UserRepository userRepository) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private EmployeeProfileBO getEmployee(Long userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException(
                    "Employee profile not found"
                ));
    }

    @Transactional
    public EmployeeHierarchyVO assignManager(
            Long employeeUserId, Long managerUserId) {

        EmployeeProfileBO employee = getEmployee(employeeUserId);

        if (!"ACTIVE".equalsIgnoreCase(employee.getEmploymentStatus())) {
            throw new RuntimeException(
                "Reporting hierarchy cannot be changed for inactive employees"
            );
        }

        if (managerUserId == null) {
            employee.setReportingManagerUserId(null);
            return convertToVO(employeeRepository.save(employee));
        }

        if (employeeUserId.equals(managerUserId)) {
            throw new RuntimeException(
                "An employee cannot be their own reporting manager"
            );
        }

        EmployeeProfileBO manager = getEmployee(managerUserId);

        if (!"ACTIVE".equalsIgnoreCase(manager.getEmploymentStatus())) {
            throw new RuntimeException(
                "Inactive employee cannot be assigned as reporting manager"
            );
        }

        // Prevent circular reporting relationships.
        Set<Long> visited = new HashSet<>();
        Long currentManagerId = managerUserId;

        while (currentManagerId != null) {

            if (currentManagerId.equals(employeeUserId)) {
                throw new RuntimeException(
                    "Circular reporting hierarchy is not allowed"
                );
            }

            if (!visited.add(currentManagerId)) {
                throw new RuntimeException(
                    "Existing circular hierarchy detected"
                );
            }

            EmployeeProfileBO currentManager =
                    employeeRepository.findByUserId(currentManagerId)
                    .orElse(null);

            if (currentManager == null) {
                break;
            }

            currentManagerId =
                    currentManager.getReportingManagerUserId();
        }

        employee.setReportingManagerUserId(managerUserId);

        return convertToVO(employeeRepository.save(employee));
    }

    public EmployeeHierarchyVO getMyHierarchy(String email) {

        UserBO user = getUser(email);
        EmployeeProfileBO employee = getEmployee(user.getId());

        EmployeeHierarchyVO result = convertToVO(employee);

        if (employee.getReportingManagerUserId() != null) {

            employeeRepository
                .findByUserId(employee.getReportingManagerUserId())
                .ifPresent(manager -> {
                    result.setReportingManagerEmployeeCode(
                        manager.getEmployeeCode()
                    );
                    result.setReportingManagerDesignation(
                        manager.getDesignation()
                    );
                });
        }

        return result;
    }

    public List<EmployeeHierarchyVO> getMyTeam(String email) {

        UserBO manager = getUser(email);

        return employeeRepository
                .findByReportingManagerUserId(manager.getId())
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    public EmployeeHierarchyVO getEmployeeHierarchy(Long employeeUserId) {

        EmployeeProfileBO employee = getEmployee(employeeUserId);
        EmployeeHierarchyVO result = convertToVO(employee);

        if (employee.getReportingManagerUserId() != null) {

            employeeRepository
                .findByUserId(employee.getReportingManagerUserId())
                .ifPresent(manager -> {
                    result.setReportingManagerEmployeeCode(
                        manager.getEmployeeCode()
                    );
                    result.setReportingManagerDesignation(
                        manager.getDesignation()
                    );
                });
        }

        result.setTeamMembers(
            employeeRepository
                .findByReportingManagerUserId(employeeUserId)
                .stream()
                .map(this::convertToVO)
                .toList()
        );

        return result;
    }

    private EmployeeHierarchyVO convertToVO(EmployeeProfileBO employee) {

        EmployeeHierarchyVO vo = new EmployeeHierarchyVO();

        vo.setUserId(employee.getUserId());
        vo.setEmployeeCode(employee.getEmployeeCode());
        vo.setDesignation(employee.getDesignation());
        vo.setEmploymentStatus(employee.getEmploymentStatus());
        vo.setReportingManagerUserId(
            employee.getReportingManagerUserId()
        );

        return vo;
    }
}
