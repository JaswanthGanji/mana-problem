
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.EmployeeJurisdictionAssignmentVO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class EmployeeJurisdictionAssignmentService {

    private final EmployeeJurisdictionAssignmentRepository assignmentRepository;
    private final EmployeeProfileRepository employeeRepository;
    private final UserRepository userRepository;
    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final MandalRepository mandalRepository;
    private final LocalBodyRepository localBodyRepository;
    private final VillageRepository villageRepository;
    private final WardRepository wardRepository;

    public EmployeeJurisdictionAssignmentService(
            EmployeeJurisdictionAssignmentRepository assignmentRepository,
            EmployeeProfileRepository employeeRepository,
            UserRepository userRepository,
            StateRepository stateRepository,
            DistrictRepository districtRepository,
            MandalRepository mandalRepository,
            LocalBodyRepository localBodyRepository,
            VillageRepository villageRepository,
            WardRepository wardRepository) {

        this.assignmentRepository = assignmentRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.stateRepository = stateRepository;
        this.districtRepository = districtRepository;
        this.mandalRepository = mandalRepository;
        this.localBodyRepository = localBodyRepository;
        this.villageRepository = villageRepository;
        this.wardRepository = wardRepository;
    }

    @Transactional
    public EmployeeJurisdictionAssignmentBO assign(
            EmployeeJurisdictionAssignmentVO vo, String adminEmail) {

        if (vo.getEmployeeProfileId() == null || vo.getStateId() == null) {
            throw new IllegalArgumentException(
                    "Employee profile ID and state ID are required");
        }

        var employee = employeeRepository.findById(vo.getEmployeeProfileId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        if (!"ACTIVE".equalsIgnoreCase(employee.getEmploymentStatus())) {
            throw new IllegalArgumentException("Employee is not active");
        }

        var admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        if (!"SUPER_ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new IllegalArgumentException("Only SUPER_ADMIN can assign jurisdictions");
        }

        if (!stateRepository.existsById(vo.getStateId())) {
            throw new IllegalArgumentException("State not found");
        }

        String type = requiredUppercase(vo.getJurisdictionType(), "Jurisdiction type");
        String assignmentType = vo.getAssignmentType() == null
                ? "PRIMARY"
                : vo.getAssignmentType().trim().toUpperCase(Locale.ROOT);

        if (!List.of("STATE", "DISTRICT", "MANDAL", "LOCAL_BODY", "VILLAGE", "WARD")
                .contains(type)) {
            throw new IllegalArgumentException("Invalid jurisdiction type");
        }

        if (!List.of("PRIMARY", "ADDITIONAL").contains(assignmentType)) {
            throw new IllegalArgumentException("Assignment type must be PRIMARY or ADDITIONAL");
        }

        validateJurisdiction(vo, type);

        LocalDate startDate = vo.getEffectiveFrom() == null
                ? LocalDate.now()
                : vo.getEffectiveFrom();

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Effective date cannot be in the past");
        }

        List<EmployeeJurisdictionAssignmentBO> existing =
                assignmentRepository.findByEmployeeProfileIdAndAssignmentStatus(
                        vo.getEmployeeProfileId(), "ACTIVE");

        boolean duplicate = existing.stream().anyMatch(a ->
                type.equals(a.getJurisdictionType())
                && same(a.getStateId(), vo.getStateId())
                && same(a.getDistrictId(), vo.getDistrictId())
                && same(a.getMandalId(), vo.getMandalId())
                && same(a.getLocalBodyId(), vo.getLocalBodyId())
                && same(a.getVillageId(), vo.getVillageId())
                && same(a.getWardId(), vo.getWardId()));

        if (duplicate) {
            throw new IllegalArgumentException(
                    "This active jurisdiction is already assigned to this employee");
        }

        EmployeeJurisdictionAssignmentBO assignment =
                new EmployeeJurisdictionAssignmentBO();

        assignment.setEmployeeProfileId(vo.getEmployeeProfileId());
        assignment.setJurisdictionType(type);
        assignment.setStateId(vo.getStateId());
        assignment.setDistrictId(vo.getDistrictId());
        assignment.setMandalId(vo.getMandalId());
        assignment.setLocalBodyId(vo.getLocalBodyId());
        assignment.setVillageId(vo.getVillageId());
        assignment.setWardId(vo.getWardId());
        assignment.setAssignmentType(assignmentType);
        assignment.setAssignmentStatus("ACTIVE");
        assignment.setEffectiveFrom(startDate);
        assignment.setAssignedByUserId(admin.getId());

        return assignmentRepository.save(assignment);
    }

    private void validateJurisdiction(
            EmployeeJurisdictionAssignmentVO vo, String type) {

        switch (type) {
            case "STATE" -> requireOnly(vo, "STATE");

            case "DISTRICT" -> {
                requireOnly(vo, "DISTRICT");
                var district = districtRepository.findById(vo.getDistrictId())
                        .orElseThrow(() -> new IllegalArgumentException("District not found"));

                if (!same(district.getState().getId(), vo.getStateId())) {
                    throw new IllegalArgumentException("District does not belong to selected state");
                }
            }

            case "MANDAL" -> {
                requireOnly(vo, "MANDAL");
                var mandal = mandalRepository.findById(vo.getMandalId())
                        .orElseThrow(() -> new IllegalArgumentException("Mandal not found"));

                if (!same(mandal.getDistrict().getId(), vo.getDistrictId())) {
                    throw new IllegalArgumentException("Mandal does not belong to selected district");
                }
                if (!same(mandal.getDistrict().getState().getId(), vo.getStateId())) {
                    throw new IllegalArgumentException("Mandal does not belong to selected state");
                }
            }

            case "LOCAL_BODY" -> {
                requireOnly(vo, "LOCAL_BODY");
                var body = localBodyRepository.findById(vo.getLocalBodyId())
                        .orElseThrow(() -> new IllegalArgumentException("Local body not found"));

                if (!same(body.getDistrict().getId(), vo.getDistrictId()) ||
                    !same(body.getDistrict().getState().getId(), vo.getStateId())) {
                    throw new IllegalArgumentException("Local body does not match selected district/state");
                }
            }

            case "VILLAGE" -> {
                requireOnly(vo, "VILLAGE");
                var village = villageRepository.findById(vo.getVillageId())
                        .orElseThrow(() -> new IllegalArgumentException("Village not found"));

                if (!same(village.getDistrict().getId(), vo.getDistrictId()) ||
                    !same(village.getMandal().getId(), vo.getMandalId()) ||
                    !same(village.getDistrict().getState().getId(), vo.getStateId())) {
                    throw new IllegalArgumentException("Village does not match selected geography");
                }

                if (vo.getLocalBodyId() != null &&
                    (village.getLocalBody() == null ||
                     !same(village.getLocalBody().getId(), vo.getLocalBodyId()))) {
                    throw new IllegalArgumentException("Village does not belong to selected local body");
                }
            }

            case "WARD" -> {
                requireOnly(vo, "WARD");
                var ward = wardRepository.findById(vo.getWardId())
                        .orElseThrow(() -> new IllegalArgumentException("Ward not found"));

                if (!same(ward.getLocalBody().getId(), vo.getLocalBodyId()) ||
                    !same(ward.getLocalBody().getDistrict().getId(), vo.getDistrictId()) ||
                    !same(ward.getLocalBody().getDistrict().getState().getId(), vo.getStateId())) {
                    throw new IllegalArgumentException("Ward does not match selected geography");
                }
            }

            default -> throw new IllegalArgumentException("Unsupported jurisdiction type");
        }
    }

    private void requireOnly(EmployeeJurisdictionAssignmentVO vo, String type) {
        boolean valid = switch (type) {
            case "STATE" ->
                vo.getDistrictId() == null && vo.getMandalId() == null &&
                vo.getLocalBodyId() == null && vo.getVillageId() == null &&
                vo.getWardId() == null;

            case "DISTRICT" ->
                vo.getDistrictId() != null && vo.getMandalId() == null &&
                vo.getLocalBodyId() == null && vo.getVillageId() == null &&
                vo.getWardId() == null;

            case "MANDAL" ->
                vo.getDistrictId() != null && vo.getMandalId() != null &&
                vo.getLocalBodyId() == null && vo.getVillageId() == null &&
                vo.getWardId() == null;

            case "LOCAL_BODY" ->
                vo.getDistrictId() != null && vo.getLocalBodyId() != null &&
                vo.getMandalId() == null && vo.getVillageId() == null &&
                vo.getWardId() == null;

            case "VILLAGE" ->
                vo.getDistrictId() != null && vo.getMandalId() != null &&
                vo.getVillageId() != null && vo.getWardId() == null;

            case "WARD" ->
                vo.getDistrictId() != null && vo.getLocalBodyId() != null &&
                vo.getWardId() != null && vo.getMandalId() == null &&
                vo.getVillageId() == null;

            default -> false;
        };

        if (!valid) {
            throw new IllegalArgumentException(
                    "Provide only the required geography IDs for " + type);
        }
    }

    private String requiredUppercase(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private boolean same(Long first, Long second) {
        return first != null && second != null && first.equals(second);
    }

    public List<EmployeeJurisdictionAssignmentBO> getAll() {
        return assignmentRepository.findAll();
    }

    public List<EmployeeJurisdictionAssignmentBO> getByEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new IllegalArgumentException("Employee not found");
        }
        return assignmentRepository.findByEmployeeProfileId(employeeId);
    }

    public List<EmployeeJurisdictionAssignmentBO> getByDistrict(Long districtId) {
        if (!districtRepository.existsById(districtId)) {
            throw new IllegalArgumentException("District not found");
        }
        return assignmentRepository.findByDistrictIdAndAssignmentStatus(
                districtId, "ACTIVE");
    }

    @Transactional
    public EmployeeJurisdictionAssignmentBO deactivate(Long id) {
        EmployeeJurisdictionAssignmentBO assignment =
                assignmentRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Jurisdiction assignment not found"));

        if (!"ACTIVE".equalsIgnoreCase(assignment.getAssignmentStatus())) {
            throw new IllegalArgumentException("Assignment is not active");
        }

        assignment.setAssignmentStatus("INACTIVE");
        assignment.setEffectiveTo(LocalDate.now());

        return assignmentRepository.save(assignment);
    }
}
