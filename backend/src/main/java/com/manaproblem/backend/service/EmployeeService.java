
package com.manaproblem.backend.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.EmployeeProfileBO;
import com.manaproblem.backend.bo.LocalBodyBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.DistrictRepository;
import com.manaproblem.backend.repository.EmployeeProfileRepository;
import com.manaproblem.backend.repository.LocalBodyRepository;
import com.manaproblem.backend.repository.MandalRepository;
import com.manaproblem.backend.repository.StateRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.EmployeeProfileVO;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeProfileRepository employeeRepository;
    private final UserRepository userRepository;
    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final MandalRepository mandalRepository;
    private final LocalBodyRepository localBodyRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> EMPLOYEE_ROLES = Set.of(
            "FIELD_OFFICER",
            "SUPERVISOR",
            "DEPARTMENT_HEAD",
            "DISTRICT_LEVEL_AUTHORITY",
            "STATE_LEVEL_AUTHORITY"
    );

    public EmployeeService(
            EmployeeProfileRepository employeeRepository,
            UserRepository userRepository,
            StateRepository stateRepository,
            DistrictRepository districtRepository,
            MandalRepository mandalRepository,
            LocalBodyRepository localBodyRepository,
            PasswordEncoder passwordEncoder) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.stateRepository = stateRepository;
        this.districtRepository = districtRepository;
        this.mandalRepository = mandalRepository;
        this.localBodyRepository = localBodyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // CREATE EMPLOYEE
    public EmployeeProfileVO createEmployee(EmployeeProfileVO vo) {

        validateRequiredFields(vo);

        String email = vo.getEmail().trim().toLowerCase();
        String employeeCode = vo.getEmployeeCode().trim().toUpperCase();
        String role = vo.getRole().trim().toUpperCase();

        if (!EMPLOYEE_ROLES.contains(role)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid employee role"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        if (employeeRepository.existsByEmployeeCode(employeeCode)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Employee code already exists"
            );
        }

        validateJurisdiction(vo);

        // Validate reporting manager
        if (vo.getReportingManagerUserId() != null) {

            if (!employeeRepository.existsByUserId(
                    vo.getReportingManagerUserId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Reporting manager must be an existing employee"
                );
            }
        }

        // Create login account
        UserBO user = new UserBO();

        user.setFullName(vo.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(vo.getPassword()));
        user.setRole(role);

        UserBO savedUser = userRepository.save(user);

        // Create employee profile
        EmployeeProfileBO employee = new EmployeeProfileBO();

        employee.setUserId(savedUser.getId());
        employee.setEmployeeCode(employeeCode);
        employee.setDesignation(vo.getDesignation().trim());
        employee.setPhoneNumber(vo.getPhoneNumber());
        employee.setEmploymentStatus("ACTIVE");

        employee.setStateId(vo.getStateId());
        employee.setDistrictId(vo.getDistrictId());
        employee.setMandalId(vo.getMandalId());
        employee.setLocalBodyId(vo.getLocalBodyId());

        employee.setReportingManagerUserId(
                vo.getReportingManagerUserId()
        );

        EmployeeProfileBO savedEmployee =
                employeeRepository.save(employee);

        return convertToVO(savedEmployee, savedUser);
    }

    // GET ALL EMPLOYEES
    @Transactional(readOnly = true)
    public List<EmployeeProfileVO> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(employee -> {

                    UserBO user = userRepository.findById(
                            employee.getUserId()
                    ).orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Employee login account not found"
                    ));

                    return convertToVO(employee, user);
                })
                .toList();
    }

    // GET EMPLOYEE BY ID
    @Transactional(readOnly = true)
    public EmployeeProfileVO getEmployeeById(Long id) {

        EmployeeProfileBO employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));

        UserBO user = userRepository.findById(employee.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee login account not found"
                ));

        return convertToVO(employee, user);
    }

    // GET EMPLOYEES BY ROLE
    @Transactional(readOnly = true)
    public List<EmployeeProfileVO> getEmployeesByRole(String role) {

        String normalizedRole = role.trim().toUpperCase();

        if (!EMPLOYEE_ROLES.contains(normalizedRole)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid employee role"
            );
        }

        return getAllEmployees().stream()
                .filter(employee ->
                        normalizedRole.equals(employee.getRole()))
                .toList();
    }

    // GET EMPLOYEES BY DISTRICT
    @Transactional(readOnly = true)
    public List<EmployeeProfileVO> getEmployeesByDistrict(Long districtId) {

        return employeeRepository.findByDistrictId(districtId)
                .stream()
                .map(employee -> getEmployeeById(employee.getId()))
                .toList();
    }

    // UPDATE EMPLOYMENT STATUS
    public EmployeeProfileVO updateEmploymentStatus(
            Long id,
            String status) {

        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Employment status is required"
            );
        }

        String normalizedStatus = status.trim().toUpperCase();

        if (!Set.of("ACTIVE", "INACTIVE", "SUSPENDED")
                .contains(normalizedStatus)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid employment status"
            );
        }

        EmployeeProfileBO employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));

        employee.setEmploymentStatus(normalizedStatus);

        EmployeeProfileBO updated =
                employeeRepository.save(employee);

        UserBO user = userRepository.findById(updated.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee login account not found"
                ));

        return convertToVO(updated, user);
    }

    // REQUIRED FIELD VALIDATION
    private void validateRequiredFields(EmployeeProfileVO vo) {

        if (vo == null
                || isBlank(vo.getFullName())
                || isBlank(vo.getEmail())
                || isBlank(vo.getPassword())
                || isBlank(vo.getRole())
                || isBlank(vo.getEmployeeCode())
                || isBlank(vo.getDesignation())
                || vo.getStateId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Required employee fields are missing"
            );
        }

        if (vo.getPassword().length() < 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters"
            );
        }
    }

    // GEOGRAPHICAL VALIDATION
    private void validateJurisdiction(EmployeeProfileVO vo) {

        if (!stateRepository.existsById(vo.getStateId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "State not found"
            );
        }

        if (vo.getDistrictId() != null) {

            if (!districtRepository.findByIdAndState_Id(
                    vo.getDistrictId(),
                    vo.getStateId()).isPresent()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "District does not belong to selected state"
                );
            }
        }

        if (vo.getMandalId() != null) {

            if (vo.getDistrictId() == null
                    || !mandalRepository.findByIdAndDistrict_Id(
                            vo.getMandalId(),
                            vo.getDistrictId()).isPresent()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Mandal does not belong to selected district"
                );
            }
        }

        if (vo.getLocalBodyId() != null) {

            if (vo.getDistrictId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "District is required for local body"
                );
            }

            List<LocalBodyBO> localBodies =
                    localBodyRepository.findByDistrict_Id(
                            vo.getDistrictId()
                    );

            boolean validLocalBody = localBodies.stream()
                    .anyMatch(body ->
                            body.getId().equals(vo.getLocalBodyId()));

            if (!validLocalBody) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Local body does not belong to selected district"
                );
            }

            if (vo.getMandalId() != null) {

                boolean validMandal = localBodies.stream()
                        .anyMatch(body ->
                                body.getId().equals(vo.getLocalBodyId())
                                && body.getMandal() != null
                                && body.getMandal().getId()
                                        .equals(vo.getMandalId()));

                if (!validMandal) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Local body does not belong to selected mandal"
                    );
                }
            }
        }
    }

    // ENTITY TO VO
    private EmployeeProfileVO convertToVO(
            EmployeeProfileBO employee,
            UserBO user) {

        EmployeeProfileVO vo = new EmployeeProfileVO();

        vo.setId(employee.getId());
        vo.setUserId(user.getId());

        vo.setFullName(user.getFullName());
        vo.setEmail(user.getEmail());
        vo.setRole(user.getRole());

        vo.setEmployeeCode(employee.getEmployeeCode());
        vo.setDesignation(employee.getDesignation());
        vo.setPhoneNumber(employee.getPhoneNumber());
        vo.setEmploymentStatus(employee.getEmploymentStatus());

        vo.setStateId(employee.getStateId());
        vo.setDistrictId(employee.getDistrictId());
        vo.setMandalId(employee.getMandalId());
        vo.setLocalBodyId(employee.getLocalBodyId());

        vo.setReportingManagerUserId(
                employee.getReportingManagerUserId()
        );

        vo.setCreatedAt(employee.getCreatedAt());
        vo.setUpdatedAt(employee.getUpdatedAt());

        return vo;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
